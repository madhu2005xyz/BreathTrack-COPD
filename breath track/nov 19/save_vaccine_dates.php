<?php
header('Content-Type: application/json');
error_reporting(E_ALL);
ini_set('display_errors', 0);

include 'config.php';

$response = [];

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $user_id = $_POST['user_id'] ?? '';
    $date_pneumococcal = $_POST['date_pneumococcal'] ?? null;
    $date_flu = $_POST['date_flu'] ?? null;
    $date_pertussis = $_POST['date_pertussis'] ?? null;
    $date_shingles1 = $_POST['date_shingles1'] ?? null;
    $date_shingles2 = $_POST['date_shingles2'] ?? null;

    if (empty($user_id)) {
        $response = [
            "status" => "error",
            "message" => "Missing user_id"
        ];
    } else {
        $sql = "INSERT INTO vaccine_dates 
                (user_id, date_pneumococcal, date_flu, date_pertussis, date_shingles1, date_shingles2)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                date_pneumococcal = VALUES(date_pneumococcal),
                date_flu = VALUES(date_flu),
                date_pertussis = VALUES(date_pertussis),
                date_shingles1 = VALUES(date_shingles1),
                date_shingles2 = VALUES(date_shingles2)";

        $stmt = $conn->prepare($sql);
        $stmt->bind_param("isssss", $user_id, $date_pneumococcal, $date_flu, $date_pertussis, $date_shingles1, $date_shingles2);

        if ($stmt->execute()) {
            $response = [
                "status" => "success",
                "message" => "Data stored successfully"
            ];
        } else {
            $response = [
                "status" => "error",
                "message" => "Database error: " . $stmt->error
            ];
        }
        $stmt->close();
    }
} else {
    $response = [
        "status" => "error",
        "message" => "Invalid request method"
    ];
}

echo json_encode($response);
