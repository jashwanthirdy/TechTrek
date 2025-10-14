<?php
// Database connection (if needed for future features)
$servername = "localhost";
$username   = "root";
$password   = "";
$dbname     = "app_db";

$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
    // Don't die on DB connection error for chatbot functionality
    error_log("Database connection failed: " . $conn->connect_error);
}

// Set CORS headers
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, GET, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");
header("Content-Type: application/json");

// Handle preflight OPTIONS request
if ($_SERVER['REQUEST_METHOD'] == 'OPTIONS') {
    http_response_code(200);
    exit();
}

// Only allow POST requests
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["status" => "error", "message" => "Method not allowed"]);
    exit();
}

// Get input data
$input = json_decode(file_get_contents("php://input"), true);

// Validate input
if (!$input || !isset($input['message'])) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Message is required"]);
    exit();
}

$userMessage = trim($input['message']);

if (empty($userMessage)) {
    http_response_code(400);
    echo json_encode(["status" => "error", "message" => "Message cannot be empty"]);
    exit();
}

// AI Configuration
$apiKey = "AIzaSyCeRt59i_Z-1-spamj-MYxn8-GHnMITPJA"; 
$model  = "gemini-1.5-flash"; // Using a more reliable model

try {
    // Create prompt for TechTrek CSE specialization context
    $prompt = "You are TechTrek Assistant, a helpful AI for Computer Science Engineering students. 
    Provide clear, concise, and practical advice about CSE specializations, career paths, and academic guidance. 
    Keep responses under 200 words and focus on actionable information.
    
    Question: " . $userMessage;

    $url = "https://generativelanguage.googleapis.com/v1beta/models/{$model}:generateContent?key={$apiKey}";

    $data = [
        "contents" => [
            [
                "parts" => [
                    ["text" => $prompt]
                ]
            ]
        ],
        "generationConfig" => [
            "temperature" => 0.7,
            "maxOutputTokens" => 300,
            "topP" => 0.8,
            "topK" => 40
        ]
    ];

    $ch = curl_init($url);
    curl_setopt_array($ch, [
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_HTTPHEADER => ["Content-Type: application/json"],
        CURLOPT_POST => true,
        CURLOPT_POSTFIELDS => json_encode($data),
        CURLOPT_TIMEOUT => 30,
        CURLOPT_CONNECTTIMEOUT => 10
    ]);

    $response = curl_exec($ch);
    $httpCode = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $curlError = curl_error($ch);
    curl_close($ch);

    if ($curlError) {
        throw new Exception("CURL Error: " . $curlError);
    }

    if ($httpCode !== 200) {
        throw new Exception("API request failed with HTTP code: " . $httpCode);
    }

    $res = json_decode($response, true);

    if (!$res || !isset($res["candidates"][0]["content"]["parts"][0]["text"])) {
        throw new Exception("Invalid API response format");
    }

    $text = $res["candidates"][0]["content"]["parts"][0]["text"];

    // Clean the response
    $cleaned = preg_replace('/[*#`]/', '', $text);   // remove *, #, `
    $cleaned = preg_replace('/\d+\./', '', $cleaned); // remove "1.", "2."
    $cleaned = preg_replace('/\s+/', ' ', $cleaned);  // collapse extra spaces
    $cleaned = trim($cleaned);

    // Return response in the format expected by Android app
    echo json_encode([
        "status" => "success",
        "reply" => $cleaned
    ], JSON_UNESCAPED_UNICODE);

} catch (Exception $e) {
    error_log("Chatbot error: " . $e->getMessage());
    
    // Return a fallback response
    echo json_encode([
        "status" => "error",
        "reply" => "I'm having trouble connecting right now. Please try again in a moment."
    ], JSON_UNESCAPED_UNICODE);
}
?>
