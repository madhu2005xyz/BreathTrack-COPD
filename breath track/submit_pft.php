<?php
header("Content-Type: application/json");
require_once "config.php";

$data = json_decode(file_get_contents("php://input"), true);

$patient_id = $data['patient_id'] ?? null;
if (empty($patient_id)) {
    echo json_encode(["status" => "error", "message" => "Missing patient ID"]);
    exit;
}

$normal = !empty($data['normal']) && $data['normal'] === "Yes" ? 1 : 0;
$mild = !empty($data['mild']) && $data['mild'] === "Yes" ? 1 : 0;
$moderate = !empty($data['moderate']) && $data['moderate'] === "Yes" ? 1 : 0;
$severe = !empty($data['severe']) && $data['severe'] === "Yes" ? 1 : 0;
$comments = $data['comments'] ?? "";
$image_base64 = $data['image'] ?? null;

// set this to your server public base url (include trailing slash)
$base_url = "http://14.139.187.229:8081/breathtrack/";
 // <-- CHANGE to your domain or IP (use https if possible)

$image_path = null;
if ($image_base64) {
    $upload_dir = 'uploads/';
    if (!is_dir($upload_dir)) mkdir($upload_dir, 0777, true);

    $file_name = $upload_dir . 'report_' . time() . '.jpg'; 
    if (file_put_contents($file_name, base64_decode($image_base64))) {
        // return full URL so Android can fetch it directly
        $image_path = $base_url . $file_name;
    }
}


try {
    $conn = (new Database())->connect();

    $table = 'pft_values';

    // 🔍 Check if a report already exists for this patient
    $checkStmt = $conn->prepare("SELECT id FROM {$table} WHERE patient_id = :pid LIMIT 1");
    $checkStmt->execute([':pid' => $patient_id]);
    $existing = $checkStmt->fetch(PDO::FETCH_ASSOC);

    if ($existing) {
        // ✅ Update existing report
        $stmt = $conn->prepare("
            UPDATE {$table} SET
                normal = :normal,
                mild = :mild,
                moderate = :moderate,
                severe = :severe,
                comments = :comments,
                image_path = :image_path,
                updated_at = NOW()
            WHERE patient_id = :pid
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
        // 🆕 Insert new report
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

    echo json_encode(["status" => "success", "message" => "PFT Values $action successfully"]);

} catch (PDOException $e) {
    echo json_encode(["status" => "error", "message" => $e->getMessage()]);
}
?>
