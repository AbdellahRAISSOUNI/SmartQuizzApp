package com.quiz.model;


public enum SecurityEventType {
	
    TAB_CHANGE("TAB_CHANGE", "Changement d'onglet détecté"),
    SCREENSHOT_ATTEMPT("SCREENSHOT", "Tentative de capture d'écran"),
    TEXT_SELECTION("TEXT_SELECTION", "Sélection de texte"),
    COPY_PASTE("COPY_PASTE", "Tentative de copier-coller"),
    RIGHT_CLICK("RIGHT_CLICK", "Clic droit détecté"),
    WINDOW_BLUR("WINDOW_BLUR", "Perte de focus de la fenêtre"),
    KEYBOARD_SHORTCUT("KEYBOARD_SHORTCUT", "Raccourci clavier suspect"),
    DEVTOOLS_OPEN("DEVTOOLS_OPEN", "Outils de développement ouverts");

    private final String code;
    private final String description;

    SecurityEventType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static SecurityEventType fromCode(String code) {
        for (SecurityEventType type : values()) {
            if (type.code.equalsIgnoreCase(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid security event type code: " + code);
    }
}