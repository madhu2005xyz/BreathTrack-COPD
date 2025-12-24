<?php
header("Content-Type: application/json");
require_once "config.php";

$data = json_decode(file_get_contents("php://input"), true);
$patient_id = $data['patient_id'] ?? null;

if (empty($patient_id)) {
    echo json_encode([
        "status" => "error",
        "message" => "Missing patient ID"
    ]);
    exit;
}

try {
    $conn = (new Database())->connect();

    $stmt = $conn->prepare("
        SELECT
            id,
            patient_id,
            ph,
            pco2,
            po2,
            hco3,
            comments,
            image_path,
            created_at,
            updated_at
        FROM abg_values
        WHERE patient_id = :pid
        ORDER BY id DESC
        LIMIT 1
    ");
    $stmt->execute([':pid' => $patient_id]);

    $row = $stmt->fetch(PDO::FETCH_ASSOC);

    if (!$row) {
        echo json_encode([
            "status" => "empty",
            "message" => "No ABG record found"
        ]);
        exit;
    }

    $imageUrl = null;
    if (!empty($row['image_path'])) {
        $imageUrl = "http://14.139.187.229:8081/breathtrack/" . $row['image_path'];
    }

    echo json_encode([
        "status" => "success",
        "data" => [
            "patient_id" => $row['patient_id'],
            "ph" => (float)$row['ph'],
            "pco2" => (float)$row['pco2'],
            "po2" => (float)$row['po2'],
            "hco3" => (float)$row['hco3'],
            "comments" => $row['comments'],
            "image_url" => $imageUrl,
            "created_at" => $row['created_at'],
            "updated_at" => $row['updated_at']
        ]
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "status" => "error",
        "message" => $e->getMessage()
    ]);
}
?>
