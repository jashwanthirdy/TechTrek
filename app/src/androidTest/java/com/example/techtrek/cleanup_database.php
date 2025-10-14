<?php
include "db_connection.php";

header('Content-Type: application/json');

echo "Starting database cleanup...\n";

try {
    // Start transaction
    $conn->begin_transaction();

    // 1. Clean up duplicate login records
    echo "Cleaning duplicate login records...\n";
    
    $delete_duplicates = "
        DELETE l1 FROM login l1
        INNER JOIN login l2 
        WHERE l1.id > l2.id 
        AND l1.email = l2.email
    ";
    
    $result = $conn->query($delete_duplicates);
    if ($result) {
        echo "Duplicate login records removed.\n";
    } else {
        echo "Error removing duplicate login records: " . $conn->error . "\n";
    }

    // 2. Clean up duplicate register records
    echo "Cleaning duplicate register records...\n";
    
    $delete_register_duplicates = "
        DELETE r1 FROM register r1
        INNER JOIN register r2 
        WHERE r1.id > r2.id 
        AND r1.email = r2.email
    ";
    
    $result = $conn->query($delete_register_duplicates);
    if ($result) {
        echo "Duplicate register records removed.\n";
    } else {
        echo "Error removing duplicate register records: " . $conn->error . "\n";
    }

    // 3. Fix plain text passwords in login table
    echo "Fixing plain text passwords...\n";
    
    $fix_passwords = "
        UPDATE login l
        INNER JOIN register r ON l.email = r.email
        SET l.password = r.password
        WHERE l.password NOT LIKE '$2y$%'
        AND r.password LIKE '$2y$%'
    ";
    
    $result = $conn->query($fix_passwords);
    if ($result) {
        echo "Plain text passwords fixed.\n";
    } else {
        echo "Error fixing passwords: " . $conn->error . "\n";
    }

    // 4. Remove orphaned records
    echo "Removing orphaned records...\n";
    
    // Remove login records without corresponding register records
    $remove_orphaned_login = "
        DELETE FROM login 
        WHERE email NOT IN (SELECT email FROM register)
    ";
    
    $result = $conn->query($remove_orphaned_login);
    if ($result) {
        echo "Orphaned login records removed.\n";
    } else {
        echo "Error removing orphaned login records: " . $conn->error . "\n";
    }

    // 5. Clean up edit_profile table
    echo "Cleaning edit_profile table...\n";
    
    // Remove records with empty passwords
    $clean_edit_profile = "
        DELETE FROM edit_profile 
        WHERE password = '' OR password IS NULL
    ";
    
    $result = $conn->query($clean_edit_profile);
    if ($result) {
        echo "Empty password records removed from edit_profile.\n";
    } else {
        echo "Error cleaning edit_profile: " . $conn->error . "\n";
    }

    // 6. Add missing records to edit_profile
    echo "Adding missing records to edit_profile...\n";
    
    $add_missing_profiles = "
        INSERT INTO edit_profile (id, name, email, password, ambition)
        SELECT r.id, r.name, r.email, r.password, r.ambition
        FROM register r
        LEFT JOIN edit_profile ep ON r.id = ep.id
        WHERE ep.id IS NULL
    ";
    
    $result = $conn->query($add_missing_profiles);
    if ($result) {
        echo "Missing edit_profile records added.\n";
    } else {
        echo "Error adding missing profiles: " . $conn->error . "\n";
    }

    // 7. Add missing records to login table
    echo "Adding missing records to login table...\n";
    
    $add_missing_login = "
        INSERT INTO login (email, password)
        SELECT r.email, r.password
        FROM register r
        LEFT JOIN login l ON r.email = l.email
        WHERE l.email IS NULL
    ";
    
    $result = $conn->query($add_missing_login);
    if ($result) {
        echo "Missing login records added.\n";
    } else {
        echo "Error adding missing login records: " . $conn->error . "\n";
    }

    // Commit transaction
    $conn->commit();
    
    echo "Database cleanup completed successfully!\n";
    
    // Show summary
    $summary = [];
    
    $result = $conn->query("SELECT COUNT(*) as count FROM register");
    $summary['register_count'] = $result->fetch_assoc()['count'];
    
    $result = $conn->query("SELECT COUNT(*) as count FROM login");
    $summary['login_count'] = $result->fetch_assoc()['count'];
    
    $result = $conn->query("SELECT COUNT(*) as count FROM edit_profile");
    $summary['edit_profile_count'] = $result->fetch_assoc()['count'];
    
    $result = $conn->query("SELECT COUNT(*) as count FROM career_suggestion");
    $summary['career_suggestion_count'] = $result->fetch_assoc()['count'];
    
    echo "Database Summary:\n";
    echo "- Register records: " . $summary['register_count'] . "\n";
    echo "- Login records: " . $summary['login_count'] . "\n";
    echo "- Edit profile records: " . $summary['edit_profile_count'] . "\n";
    echo "- Career suggestion records: " . $summary['career_suggestion_count'] . "\n";

} catch (Exception $e) {
    // Rollback transaction on error
    $conn->rollback();
    echo "Error during cleanup: " . $e->getMessage() . "\n";
}

$conn->close();
?>






