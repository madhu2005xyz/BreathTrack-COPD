<?php
header("Content-Type: application/json");
require_once "config.php";

$patient_id = $_GET['patient_id'] ?? null;

if (!$patient_id) {
    echo json_encode(["status" => "error", "message" => "Missing patient_id"]);
    exit;
}

$sql = "DELETE FROM patients WHERE patient_id = ?";
$stmt = $conn->prepare($sql);
$stmt->bind_param("s", $patient_id);

if ($stmt->execute()) {
    echo json_encode(["status" => "success", "message" => "Patient deleted"]);
} else {
    echo json_encode(["status" => "error", "message" => "Failed to delete"]);
}
?>
