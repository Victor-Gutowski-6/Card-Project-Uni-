package cardgame;

public final class Card {
    private final int value;

    // Constructor
    public Card(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Card value must be positive.");
        }
        this.value = value;
    }

    // Getter
    public int getValue() {return value;}

    // This converts the int value into a string (for logging purposes)
    @Override
    public String toString() {
        return String.valueOf(value);
    }
}