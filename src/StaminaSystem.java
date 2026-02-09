public class StaminaSystem {

    public float maxStamina = 100f;
    public float currentStamina = 100f;
    public float staminaDrainRate = 10f;
    public float staminaRegenRate = 5f;

    public static boolean isWaiting = false;
    public static boolean isWaited = false;

    private float waitStartTime = 0f;
    private float waitDuration = 3f;

    // UI (framework'e göre bağlanır)
    public UISlider staminaSlider;
    public UIText staminaText;

    // Renkler
    public UIColor fullStaminaColor = UIColor.GREEN;
    public UIColor lowStaminaColor = UIColor.RED;
    public UIColor targetColor = UIColor.GREEN;

    // Ses
    public AudioPlayer staminaOverSFX;

    public StaminaSystem() {
        currentStamina = maxStamina;
        updateUI();
    }

    // Game loop içinden çağrılır
    public void update(float deltaTime, boolean shiftPressed, float currentTime) {
        handleStamina(deltaTime, shiftPressed, currentTime);
        updateUI();
    }

    private void handleStamina(float deltaTime, boolean shiftPressed, float currentTime) {

        if (isWaiting) {
            if (currentTime - waitStartTime >= waitDuration) {
                isWaiting = false;
                isWaited = true;
                currentStamina += staminaRegenRate * deltaTime;
            }
        } 
        else {

            if (currentStamina <= 1f) {
                isWaited = false;
                isWaiting = true;
                waitStartTime = currentTime;

                if (staminaOverSFX != null)
                    staminaOverSFX.play();
            }

            else if (shiftPressed && currentStamina > 20f) {
                currentStamina -= staminaDrainRate * deltaTime;
            }

            else {
                currentStamina += staminaRegenRate * deltaTime;
            }

            // sınırlar
            if (currentStamina < 0) currentStamina = 0;
            if (currentStamina > maxStamina) currentStamina = maxStamina;
        }
    }

    private void updateUI() {

        if (currentStamina <= 20f)
            targetColor = lowStaminaColor;
        else
            targetColor = fullStaminaColor;

        // Slider
        if (staminaSlider != null) {
            float normalized = currentStamina / maxStamina;
            staminaSlider.setValue(normalized);
            staminaSlider.setColor(targetColor);
        }

        // Text
        if (staminaText != null) {
            staminaText.setText(String.valueOf((int) currentStamina));

            if (currentStamina <= 1f || isWaited)
                staminaText.setColor(UIColor.RED);
            else if (currentStamina > 20f) {
                isWaited = false;
                staminaText.setColor(UIColor.GREEN);
            }
        }
    }
}
