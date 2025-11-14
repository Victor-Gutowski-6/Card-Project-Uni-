package cardgame;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class CardTest {

    /* === Card Constructor Tests === */
    @Test
    public void testCardConstructor () {
        int intValue = 5;
        Card card = new Card(intValue);
        assertEquals(intValue, card.getValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCardConstructorNegative() {
        new Card(-1);
    }

    @Test (expected = IllegalArgumentException.class)
    public void testCardConstructorString() {
        new Card(Integer.parseInt("A"));
    }
    
    /* === toString Tests === */
    @Test 
    public void testToString() {
        int intValue = 6;
        Card card = new Card(intValue);

        String result = card.toString();
        assertEquals("6", result);
    }
}
