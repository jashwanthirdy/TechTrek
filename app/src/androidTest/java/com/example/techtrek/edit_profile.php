<?php
include "db_connection.php";
session_start();

header('Content-Type: application/json');

// Disable error display in production
error_reporting(0);
ini_set('display_errors', 0);

// Function to validate email format
function isValidEmail($email) {
    return filter_var($email, FILTER_VALIDATE_EMAIL) !== false;
}

// Function to validate password strength
function isValidPassword($password) {
    // At least 8 characters, 1 uppercase, 1 lowercase, 1 number
    return strlen($password) >= 8 && 
           preg_match('/[A-Z]/', $password) && 
           preg_match('/[a-z]/', $password) && 
           preg_match('/[0-9]/', $password);
}

// Function to sanitize input
function sanitizeInput($input) {
    return htmlspecialchars(trim($input), ENT_QUOTES, 'UTF-8');
}

// Check if user is logged in
if (!isset($_SESSION['user_id'])) {
    http_response_code(401);
    echo json_encode([
        "status" => "error", 
        "message" => "Please login first to edit your profile"
    ]);
    exit;
}

$user_id = $_SESSION['user_id'];

// Only allow POST method
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "status" => "error", 
        "message" => "Only POST method is allowed"
    ]);
    exit;
}

// Get JSON data from request
$data = json_decode(file_get_contents("php://input"), true);

if (!$data || !is_array($data)) {
    http_response_code(400);
    echo json_encode([
        "status" => "error", 
        "message" => "Invalid input data. Please provide valid JSON."
    ]);
    exit;
}

try {
    // Start transaction
    $conn->begin_transaction();

    $fields = [];
    $params = [];
    $types = "";
    $email_updated = false;
    $password_updated = false;
    $old_email = "";

    // Get current user data from register table
    $get_current = $conn->prepare("SELECT name, email, password, ambition FROM register WHERE id = ?");
    $get_current->bind_param("i", $user_id);
    $get_current->execute();
    $current_result = $get_current->get_result();
    
    if ($current_result->num_rows === 0) {
        throw new Exception("User not found in database");
    }
    
    $current_data = $current_result->fetch_assoc();
    $old_email = $current_data['email'];
    $get_current->close();

    // Process name field
    if (isset($data['name']) && !empty($data['name'])) {
        $name = sanitizeInput($data['name']);
        if (strlen($name) < 2 || strlen($name) > 100) {
            throw new Exception("Name must be between 2 and 100 characters");
        }
        $fields[] = "name = ?";
        $params[] = $name;
        $types .= "s";
    }

    // Process email field
    if (isset($data['email']) && !empty($data['email'])) {
        $new_email = sanitizeInput($data['email']);
        
        if (!isValidEmail($new_email)) {
            throw new Exception("Invalid email format");
        }
        
        // Check if new email already exists for another user
        if ($new_email !== $old_email) {
            $check_email = $conn->prepare("SELECT id FROM register WHERE email = ? AND id != ?");
            $check_email->bind_param("si", $new_email, $user_id);
            $check_email->execute();
            $email_result = $check_email->get_result();
            
            if ($email_result->num_rows > 0) {
                throw new Exception("Email already exists for another user");
            }
            $check_email->close();
        }
        
        $fields[] = "email = ?";
        $params[] = $new_email;
        $types .= "s";
        $email_updated = true;
    }

    // Process ambition field
    if (isset($data['ambition']) && !empty($data['ambition'])) {
        $ambition = sanitizeInput($data['ambition']);
        if (strlen($ambition) > 255) {
            throw new Exception("Ambition is too long (maximum 255 characters)");
        }
        $fields[] = "ambition = ?";
        $params[] = $ambition;
        $types .= "s";
    }

    // Process password field
    if (isset($data['password']) && !empty($data['password'])) {
        if (!isValidPassword($data['password'])) {
            throw new Exception("Password must be at least 8 characters with uppercase, lowercase, and number");
        }
        
        $new_password = password_hash($data['password'], PASSWORD_BCRYPT);
        $fields[] = "password = ?";
        $params[] = $new_password;
        $types .= "s";
        $password_updated = true;
    }

    // Check if any fields were provided for update
    if (empty($fields)) {
        throw new Exception("No fields provided for update. Please provide at least one field to update.");
    }

    // Update register table
    $sql = "UPDATE register SET " . implode(", ", $fields) . " WHERE id = ?";
    $params[] = $user_id;
    $types .= "i";

    $stmt = $conn->prepare($sql);
    if (!$stmt) {
        throw new Exception("Database prepare failed: " . $conn->error);
    }

    if (!$stmt->bind_param($types, ...$params)) {
        throw new Exception("Database bind failed: " . $stmt->error);
    }

    if (!$stmt->execute()) {
        throw new Exception("Database update failed: " . $stmt->error);
    }
    
    $affected_rows = $stmt->affected_rows;
    $stmt->close();

    if ($affected_rows === 0) {
        throw new Exception("No changes were made to your profile");
    }

    // Update login table if email or password changed
    if ($email_updated || $password_updated) {
        $new_email = isset($data['email']) ? sanitizeInput($data['email']) : $old_email;
        $new_password = !empty($data['password']) ? password_hash($data['password'], PASSWORD_BCRYPT) : $current_data['password'];
        
        // Update login table
        $update_login = $conn->prepare("UPDATE login SET email = ?, password = ? WHERE email = ?");
        $update_login->bind_param("sss", $new_email, $new_password, $old_email);
        
        if (!$update_login->execute()) {
            throw new Exception("Failed to update login credentials");
        }
        $update_login->close();
    }

    // Commit transaction
    $conn->commit();
    
    // Get updated user data
    $get_updated = $conn->prepare("SELECT name, email, ambition FROM register WHERE id = ?");
    $get_updated->bind_param("i", $user_id);
    $get_updated->execute();
    $updated_result = $get_updated->get_result();
    $updated_data = $updated_result->fetch_assoc();
    $get_updated->close();
    
    echo json_encode([
        "status" => "success", 
        "message" => "Profile updated successfully",
        "user" => [
            "id" => $user_id,
            "name" => $updated_data['name'],
            "email" => $updated_data['email'],
            "ambition" => $updated_data['ambition']
        ],
        "updated_fields" => array_keys($data)
    ]);
    
} catch (Exception $e) {
    // Rollback transaction on error
    $conn->rollback();
    
    echo json_encode([
        "status" => "error", 
        "message" => $e->getMessage()
    ]);
}

$conn->close();
?>
