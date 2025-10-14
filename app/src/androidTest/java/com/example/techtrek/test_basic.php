<?php
// Basic test to check if PHP is working correctly
header("Content-Type: application/json");

echo json_encode([
    "status" => "success",
    "message" => "PHP is working correctly!",
    "timestamp" => date("Y-m-d H:i:s"),
    "php_version" => phpversion(),
    "curl_available" => function_exists('curl_init'),
    "json_available" => function_exists('json_encode')
]);
?>




