<?php
header("Content-Type: application/json");
include "db_config.php";

$patient_id = $_POST['patient_id'];
$ph   = $_POST['ph'];
$pco2 = $_POST['pco2'];
$po2  = $_POST['po2'];
$hco3 = $_POST['hco3'];

$apiKey = "YOUR_GEMINI_API_KEY";

$prompt = "You are a medical assistant AI. Analyze the following ABG values "
        . "for a COPD patient. Do not diagnose. Provide observations and care suggestions.\n\n"
        . "pH: $ph\nPaCO2: $pco2 mmHg\nPaO2: $po2 mmHg\nHCO3: $hco3 mEq/L";

$data = [
    "contents" => [
        [
            "parts" => [
                ["text" => $prompt]
            ]
        ]
    ]
];

$ch = curl_init();
curl_setopt($ch, CURLOPT_URL,
    "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent?key=$apiKey"
);
curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
curl_setopt($ch, CURLOPT_POST, true);
curl_setopt($ch, CURLOPT_HTTPHEADER, ["Content-Type: application/json"]);
curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($data));

$response = curl_exec($ch);
curl_close($ch);

$json = json_decode($response, true);
$aiText = $json['candidates'][0]['content']['parts'][0]['text'];

$sql = "INSERT INTO ai_insights(patient_id, ph, pco2, po2, hco3, ai_result)
        VALUES ('$patient_id', '$ph', '$pco2', '$po2', '$hco3', '$aiText')";
mysqli_query($conn, $sql);

echo json_encode([
    "status" => "success",
    "ai_insight" => $aiText
]);
?>
