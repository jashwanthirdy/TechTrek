<?php
// Test PHP configuration and basic functionality
echo "PHP is working!<br>";
echo "PHP Version: " . phpversion() . "<br>";
echo "Current time: " . date("Y-m-d H:i:s") . "<br>";

// Test JSON
$test_array = ["status" => "success", "message" => "PHP is working"];
echo "JSON test: " . json_encode($test_array) . "<br>";

// Test if we can set headers
if (headers_sent()) {
    echo "Headers already sent<br>";
} else {
    echo "Headers can be set<br>";
}

// Test cURL
if (function_exists('curl_init')) {
    echo "cURL is available<br>";
} else {
    echo "cURL is NOT available<br>";
}

// Test error reporting
echo "Error reporting level: " . error_reporting() . "<br>";
echo "Display errors: " . (ini_get('display_errors') ? 'ON' : 'OFF') . "<br>";

// Test file permissions
echo "Current directory: " . getcwd() . "<br>";
echo "File exists: " . (file_exists(__FILE__) ? 'YES' : 'NO') . "<br>";
?>




