<?php
header("Content-Type: application/json");
require_once "config.php";

$data = json_decode(file_get_contents("php://input"), true);

$patient_id = $data['patient_id'] ?? null;
$ph   = $data['ph'] ?? null;
$pco2 = $data['pco2'] ?? null;
$po2  = $data['po2'] ?? null;
$hco3 = $data['hco3'] ?? null;
$comments = $data['comments'] ?? "";
$image_base64 = $data['image'] ?? null;

if (empty($patient_id) || $ph === null || $pco2 === null || $po2 === null || $hco3 === null) {
    echo json_encode([
        "status" => "error",
        "message" => "Missing required ABG values"
    ]);
    exit;
}

/* ---------- IMAGE UPLOAD ---------- */
$image_path = null;
if (!empty($image_base64)) {
    $upload_dir = "uploads/";
    if (!is_dir($upload_dir)) {
        mkdir($upload_dir, 0777, true);
    }
    $file_name = $upload_dir . "abg_" . time() . ".jpg";
    if (file_put_contents($file_name, base64_decode($image_base64))) {
        $image_path = $file_name;
    }
}

try {
    $conn = (new Database())->connect();

    /* CHECK EXISTING */
    $check = $conn->prepare("SELECT id FROM abg_values WHERE patient_id = :pid LIMIT 1");
    $check->execute([':pid' => $patient_id]);
    $exists = $check->fetch(PDO::FETCH_ASSOC);

    if ($exists) {
        // UPDATE
        $stmt = $conn->prepare("
            UPDATE abg_values SET
                ph = :ph,
                pco2 = :pco2,
                po2 = :po2,
                hco3 = :hco3,
                comments = :comments,
                image_path = :image_path,
                updated_at = NOW()
            WHERE patient_id = :pid
        ");
    } else {
        // INSERT
        $stmt = $conn->prepare("
            INSERT INTO abg_values
            (patient_id, ph, pco2, po2, hco3, comments, image_path, created_at)
            VALUES
            (:pid, :ph, :pco2, :po2, :hco3, :comments, :image_path, NOW())
        ");
    }

    $stmt->execute([
        ':pid' => $patient_id,
        ':ph' => $ph,
        ':pco2' => $pco2,
        ':po2' => $po2,
        ':hco3' => $hco3,
        ':comments' => $comments,
        ':image_path' => $image_path
    ]);

    echo json_encode([
        "status" => "success",
        "message" => "ABG report saved successfully"
    ]);

} catch (PDOException $e) {
    echo json_encode([
        "status" => "error",
        "message" => $e->getMessage()
    ]);
}
?>
