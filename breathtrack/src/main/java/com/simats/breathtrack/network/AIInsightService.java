package com.simats.breathtrack.network;

public class AIInsightService {

    // =========================
    // AI CLINICAL INSIGHT
    // =========================
    public static String getAIInsight(double ph, double pco2, double po2, double hco3) {

        StringBuilder s = new StringBuilder();
        s.append("AI Clinical Insight\n");
        s.append("────────────────────\n");

        // pH
        if (ph < 7.35) s.append("• Acidemia detected (low pH).\n");
        else if (ph > 7.45) s.append("• Alkalemia detected (high pH).\n");
        else s.append("• Blood pH is within normal range.\n");

        // CO2
        if (pco2 > 45) s.append("• Respiratory acidosis (CO₂ retention).\n");
        else if (pco2 < 35) s.append("• Respiratory alkalosis.\n");
        else s.append("• CO₂ level is normal.\n");

        // HCO3
        if (hco3 > 26) s.append("• Metabolic alkalosis.\n");
        else if (hco3 < 22) s.append("• Metabolic acidosis.\n");
        else s.append("• Bicarbonate level is normal.\n");

        // Oxygen
        if (po2 < 60) s.append("• Severe hypoxemia detected.\n");
        else if (po2 < 80) s.append("• Mild hypoxemia detected.\n");
        else s.append("• Oxygenation is adequate.\n");

        s.append("\n⚠ AI-generated clinical support only.\n");
        s.append("Final diagnosis must be made by a doctor.");

        return s.toString();
    }

    // =========================
    // AI QUESTION ANSWER ENGINE
    // =========================
    public static String answerUserQuestion(
            String q, double ph, double pco2, double po2, double hco3) {

        q = q.toLowerCase().trim();
        StringBuilder r = new StringBuilder();

        // ---------- FOOD ----------
        if (q.contains("food") || q.contains("diet") || q.contains("eat")) {
            r.append("For better respiratory health:\n");
            r.append("• Eat protein-rich foods (eggs, fish, pulses)\n");
            r.append("• Include fruits and vegetables\n");
            r.append("• Drink plenty of fluids\n");
            r.append("• Avoid excess salt and fried foods\n");
            r.append("• Avoid smoking and alcohol\n");
            return disclaimer(r);
        }

        // ---------- HEALTH CONDITION ----------
        if (q.contains("health") || q.contains("condition")) {
            r.append("Your ABG values suggest:\n");

            if (ph < 7.35) r.append("• Acidic blood condition.\n");
            if (pco2 > 45) r.append("• CO₂ retention affecting breathing.\n");
            if (po2 < 80) r.append("• Reduced oxygen levels.\n");

            if (ph >= 7.35 && pco2 <= 45 && po2 >= 80)
                r.append("• Overall parameters are stable.\n");

            return disclaimer(r);
        }

        // ---------- IMPROVEMENT ----------
        if (q.contains("improve") || q.contains("better") || q.contains("care")) {
            r.append("To improve your condition:\n");
            r.append("• Take prescribed medications regularly\n");
            r.append("• Practice breathing exercises\n");
            r.append("• Avoid pollution, dust, and smoke\n");
            r.append("• Monitor symptoms and oxygen levels\n");
            return disclaimer(r);
        }

        // ---------- REPORT EXPLANATION ----------
        if (q.contains("report") || q.contains("explain") || q.contains("clearly")) {
            r.append("ABG Report Summary:\n");

            r.append(ph < 7.35 ? "• pH low → Acidosis\n"
                    : ph > 7.45 ? "• pH high → Alkalosis\n"
                    : "• pH normal\n");

            r.append(pco2 > 45 ? "• High CO₂ → Respiratory acidosis\n"
                    : pco2 < 35 ? "• Low CO₂ → Respiratory alkalosis\n"
                    : "• CO₂ normal\n");

            r.append(po2 < 80 ? "• Oxygen level reduced\n"
                    : "• Oxygen level adequate\n");

            return disclaimer(r);
        }

        // ---------- DANGER ----------
        if (q.contains("danger") || q.contains("serious")) {
            if (po2 < 60) {
                r.append("Your oxygen level is critically low.\n");
                r.append("Immediate medical attention is advised.\n");
            } else {
                r.append("No immediate danger detected.\n");
                r.append("Continue monitoring your health.\n");
            }
            return disclaimer(r);
        }

        // ---------- PARAMETERS ----------
        if (q.contains("ph")) {
            r.append(ph < 7.35 ? "Your pH is low (acidosis).\n"
                    : ph > 7.45 ? "Your pH is high (alkalosis).\n"
                    : "Your pH is normal.\n");
            return disclaimer(r);
        }

        if (q.contains("co2") || q.contains("pco2")) {
            r.append(pco2 > 45
                    ? "High CO₂ indicates hypoventilation.\n"
                    : "CO₂ level is acceptable.\n");
            return disclaimer(r);
        }

        if (q.contains("oxygen") || q.contains("po2")) {
            r.append(po2 < 80
                    ? "Oxygen level is lower than normal.\n"
                    : "Oxygenation is adequate.\n");
            return disclaimer(r);
        }

        // ---------- DEFAULT ----------
        r.append("Your question relates to respiratory health.\n");
        r.append("ABG values should be interpreted with symptoms and history.\n");
        return disclaimer(r);
    }

    // =========================
    // DISCLAIMER
    // =========================
    private static String disclaimer(StringBuilder r) {
        r.append("\n⚠ This is AI-generated clinical guidance.\n");
        r.append("Please consult a qualified doctor for final diagnosis.");
        return r.toString();
    }
}
