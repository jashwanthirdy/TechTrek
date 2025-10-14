<?php
// Simplified chatbot for testing
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");

// Get input
$input = json_decode(file_get_contents("php://input"), true);

if (!$input || !isset($input['message'])) {
    echo json_encode(["status" => "error", "message" => "Message is required"]);
    exit();
}

$userMessage = trim($input['message']);

if (empty($userMessage)) {
    echo json_encode(["status" => "error", "message" => "Message cannot be empty"]);
    exit();
}

// For now, return a simple response to test the format
$response = "Hello! You asked: '" . $userMessage . "'. This is a test response from the TechTrek chatbot.";

echo json_encode([
    "status" => "success",
    "reply" => $response
]);
?>




