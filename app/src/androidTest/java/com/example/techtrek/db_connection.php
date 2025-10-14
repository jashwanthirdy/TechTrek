<?php
// Database configuration - should be in environment variables in production
$servername = "localhost";
$username   = "root";
$password   = "";
$dbname     = "app_db";

// Create connection with error handling
try {
    $conn = new mysqli($servername, $username, $password, $dbname);
    
    // Check connection
    if ($conn->connect_error) {
        error_log("Database connection failed: " . $conn->connect_error);
        throw new Exception("Database connection failed");
    }
    
    // Set character set
    $conn->set_charset("utf8mb4");
    
    // Set timezone
    $conn->query("SET time_zone = '+00:00'");
    
} catch (Exception $e) {
    // Log error for debugging
    error_log("Database connection error: " . $e->getMessage());
    
    // Return generic error to client
    if (isset($_SERVER['HTTP_ACCEPT']) && strpos($_SERVER['HTTP_ACCEPT'], 'application/json') !== false) {
        header('Content-Type: application/json');
        http_response_code(500);
        echo json_encode([
            "status" => "error",
            "message" => "Database connection error"
        ]);
    } else {
        http_response_code(500);
        echo "Database connection error";
    }
    exit;
}
?>
