package com.bancoestudio.domain.model;

public enum Dificultad {

    FACIL("fácil: preguntas de recordar definiciones, conceptos y datos explícitos del material"),
    MEDIA("media: preguntas de comprensión y aplicación directa de los conceptos del material"),
    DIFICIL("difícil: preguntas de análisis, ejercicios de varios pasos y distractores muy plausibles");

    private final String descripcionPrompt;

    Dificultad(String descripcionPrompt) {
        this.descripcionPrompt = descripcionPrompt;
    }

    public String descripcionPrompt() {
        return descripcionPrompt;
    }
}
