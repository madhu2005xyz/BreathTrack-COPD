<?php
header("Content-Type: application/json");
require_once "config.php";

/* IMPORTANT — FIX LARGE BASE64 INPUT ISSUES */
ini_set('post_max_size', '50M');
ini_set('upload_max_filesize', '50M');
ini_set('memory_limit', '256M');
ini_set('max_execution_time', 300);

/* Read raw JSON — Android sends large Base64 */
$raw = file_get_contents("php://input");

/* Optional: debug log */
// file_put_contents("debug_abg_raw.txt", $raw);

$data = json_decode($raw, true);

$patient_id = $data['patient_id'] ?? null;

if (empty($patient_id)) {
    echo json_encode(["status" => "error", "message" => "Missing patient ID"]);
    exit;
}

/* Condition checks */
$normal = !empty($data['normal']) && $data['normal'] === "Yes" ? 1 : 0;
$mild = !empty($data['mild']) && $data['mild'] === "Yes" ? 1 : 0;
$moderate = !empty($data['moderate']) && $data['moderate'] === "Yes" ? 1 : 0;
$severe = !empty($data['severe']) && $data['severe'] === "Yes" ? 1 : 0;

$comments = $data['comments'] ?? "";

/* IMPORTANT BASE64 FIX */
$image_base64 = $data['image'] ?? null;
$image_base64 = str_replace(' ', '+', $image_base64);   // PHP trims spaces incorrectly

/* Base URL */
$base_url = "http://14.139.187.229:8081/breathtrack/";

$image_path = null;

if (!empty($image_base64)) {
    $upload_dir = "uploads/";
    if (!is_dir($upload_dir)) mkdir($upload_dir, 0777, true);

    $file_name = "abg_report_" . time() . ".jpg";
    $full_path = $upload_dir . $file_name;

    $decoded = base64_decode($image_base64);

    if ($decoded !== false && file_put_contents($full_path, $decoded)) {
        $image_path = $base_url . $full_path;
    }
}

try {
    $conn = (new Database())->connect();

    $table = "abg_values";

    // Check existing
    $check = $conn->prepare("SELECT id FROM {$table} WHERE patient_id = :pid LIMIT 1");
    $check->execute([':pid' => $patient_id]);
    $exists = $check->fetch(PDO::FETCH_ASSOC);

    if ($exists) {
        // Update
        $stmt = $conn->prepare("
            UPDATE {$table}
            SET normal=:normal, mild=:mild, moderate=:moderate, severe=:severe,
                comments=:comments, image_path=:image_path, updated_at=NOW()
            WHERE patient_id=:pid
        ");
        $stmt->execute([
            ':pid' => $patient_id,
            ':normal' => $normal,
            ':mild' => $mild,
            ':moderate' => $moderate,
            ':severe' => $severe,
            ':comments' => $comments,
            ':image_path' => $image_path
        ]);
        $action = "updated";
    } else {
        // Insert
        $stmt = $conn->prepare("
            INSERT INTO {$table} (patient_id, normal, mild, moderate, severe, comments, image_path, created_at)
            VALUES (:pid, :normal, :mild, :moderate, :severe, :comments, :image_path, NOW())
        ");
        $stmt->execute([
            ':pid' => $patient_id,
            ':normal' => $normal,
            ':mild' => $mild,
            ':moderate' => $moderate,
            ':severe' => $severe,
            ':comments' => $comments,
            ':image_path' => $image_path
        ]);
        $action = "submitted";
    }

    echo json_encode(["status" => "success", "message" => "ABG report $action successfully"]);

} catch (PDOException $e) {
    echo json_encode(["status" => "error", "message" => $e->getMessage()]);
}
?>
