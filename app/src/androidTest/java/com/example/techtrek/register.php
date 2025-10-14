<?php
header('Content-Type: application/json');
include("db_connection.php");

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

if ($_SERVER['REQUEST_METHOD'] == 'POST') {
    try {
        $data = json_decode(file_get_contents("php://input"), true);
        
        if (!$data) {
            throw new Exception("Invalid JSON data");
        }

        // Validate required fields
        if (empty($data['name']) || empty($data['email']) || empty($data['password']) || empty($data['ambition'])) {
            throw new Exception("All fields are required");
        }

        $name = sanitizeInput($data['name']);
        $email = sanitizeInput($data['email']);
        $password = $data['password']; // Don't sanitize password before hashing
        $ambition = sanitizeInput($data['ambition']);

        // Validate email format
        if (!isValidEmail($email)) {
            throw new Exception("Invalid email format");
        }

        // Validate password strength
        if (!isValidPassword($password)) {
            throw new Exception("Password must be at least 8 characters with uppercase, lowercase, and number");
        }

        // Validate name length
        if (strlen($name) < 2 || strlen($name) > 100) {
            throw new Exception("Name must be between 2 and 100 characters");
        }

        // Validate ambition length
        if (strlen($ambition) > 255) {
            throw new Exception("Ambition is too long");
        }

        // Start transaction
        $conn->begin_transaction();

        try {
            // Check if email already exists
            $check = $conn->prepare("SELECT id FROM register WHERE email = ?");
            $check->bind_param("s", $email);
            $check->execute();
            $result = $check->get_result();

            if ($result->num_rows > 0) {
                throw new Exception("Email already registered");
            }
            $check->close();

            // Hash password
            $hashed_password = password_hash($password, PASSWORD_BCRYPT);

            // Insert new user
            $stmt = $conn->prepare("INSERT INTO register (name, email, password, ambition) VALUES (?, ?, ?, ?)");
            $stmt->bind_param("ssss", $name, $email, $hashed_password, $ambition);

            if (!$stmt->execute()) {
                throw new Exception("Registration failed: " . $stmt->error);
            }

            $user_id = $stmt->insert_id;
            $stmt->close();

            // Also insert into login table for consistency
            $login_stmt = $conn->prepare("INSERT INTO login (email, password) VALUES (?, ?)");
            $login_stmt->bind_param("ss", $email, $hashed_password);
            $login_stmt->execute();
            $login_stmt->close();

            // Commit transaction
            $conn->commit();

            echo json_encode([
                "status" => "success",
                "message" => "Registration successful",
                "user_id" => $user_id
            ]);

        } catch (Exception $e) {
            // Rollback transaction on error
            $conn->rollback();
            throw $e;
        }

    } catch (Exception $e) {
        echo json_encode([
            "status" => "error",
            "message" => $e->getMessage()
        ]);
    }

    $conn->close();
} else {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Method not allowed"
    ]);
}
?>
