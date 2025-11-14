package cardgame;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import org.junit.Test;

/*
 * Similarly as for the Player tests we will not be testing all the classes,
 * The classes we will not be testing are:
 * askforPlayers,
 *               This is inherintly tested when the progam is ran.
 * 
 * askForAndLoadPack,
 *                   This uses both loadPack and validatePackSize which are tested individually, and nothing can go wrong outside those methods.
 * 
 * dealHands,
 *           This method is trivial and only uses previously tested methods.
 * 
 * fillDecks,
 *           This method is also trivial and only uses previously tested methods.
 * 
 * main,
 *      Obviously just tested when running the program.
 */

public class CardGameTest {
    
    /* === validatePackSize Tests === */
    @Test
    public void testValidatePackSizeNotEnoughCards() {
        try {
            java.lang.reflect.Method method = CardGame.class.getDeclaredMethod("validatePackSize", java.util.List.class, int.class);
            method.setAccessible(true);

            // Test with valid pack size
            java.util.List<Integer> validPack = java.util.Arrays.asList(new Integer[32]); // 8*4 = 32
            method.invoke(null, validPack, 4);

            // Test with invalid pack size
            java.util.List<Integer> invalidPack = java.util.Arrays.asList(new Integer[31]);
            try {
                method.invoke(null, invalidPack, 2);
                assert false : "Expected IllegalArgumentException for invalid pack size";
            } catch (java.lang.reflect.InvocationTargetException e) {
                assert e.getCause() instanceof IllegalArgumentException : "Expected IllegalArgumentException";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testValidatePackSizeMoreThanEnoughCards() {
        try {
            java.lang.reflect.Method method = CardGame.class.getDeclaredMethod("validatePackSize", java.util.List.class, int.class);
            method.setAccessible(true);

            // Test with valid pack size
            java.util.List<Integer> validPack = java.util.Arrays.asList(new Integer[32]); // 8*4 = 32
            method.invoke(null, validPack, 4); // Should not throw exception

            // Test with invalid pack size
            java.util.List<Integer> invalidPack = java.util.Arrays.asList(new Integer[34]);
            try {
                method.invoke(null, invalidPack, 2);
                assert false : "Expected IllegalArgumentException for invalid pack size";
            } catch (java.lang.reflect.InvocationTargetException e) {
                assert e.getCause() instanceof IllegalArgumentException : "Expected IllegalArgumentException";
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* === loadPack Tests ===*/
    @Test
    public void testLoadPackValidPack() throws Exception {
        Path path = Path.of(getClass().getClassLoader().getResource("ValidPackSize32.txt").toURI());
        Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Integer> values = (List<Integer>) method.invoke(null, path);

        assertEquals("Expected 32 integers in the pack", 32, values.size());
    }

    @Test
    public void testLoadPackNegativeIntegers() throws Exception {
        Path path = Path.of(getClass().getClassLoader().getResource("NegativePackSize32.txt").toURI());
        Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
        method.setAccessible(true);

        try {
            method.invoke(null, path);
            fail("Expected NumberFormatException for negative integers in pack");
        }catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }

    @Test
    public void testLoadPackFloats() throws Exception {
        Path path = Path.of(getClass().getClassLoader().getResource("FloatPackSize32.txt").toURI());
        Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
        method.setAccessible(true);

        try {
            method.invoke(null, path);
            fail("Expected NumberFormatException for floats in pack");
        }catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }

    /*
     * This test is mainly for insight into the program,
     * Although this test will pass as long as theres 4n integers in the pack (including 0),
     * this pack would be rejected anyway in the card class when checking for valid cards.
     */
    @Test
    public void testLoadPackWith0() {
        try {
            Path path = Path.of(getClass().getClassLoader().getResource("ZeroPackSize32.txt").toURI());
            Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
            method.setAccessible(true);

            @SuppressWarnings("unchecked")
            List<Integer> values = (List<Integer>) method.invoke(null, path);

            assertEquals("Expected 32 integers in the pack", 32, values.size());
        } catch (Exception e) {
            e.printStackTrace();
            fail("Unexpected exception: " + e.getMessage());
        }
    }

    @Test
    public void testLoadPackMissedLines() throws Exception {
        Path path = Path.of(getClass().getClassLoader().getResource("MissedLinePackSize32.txt").toURI());
        Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<Integer> values = (List<Integer>) method.invoke(null, path);

        assertEquals("Expected 32 integers in the pack", 32, values.size());
    }

    @Test
    public void testLoadPackWithString() {
        try {
            Path path = Path.of(getClass().getClassLoader().getResource("StringPackSize32.txt").toURI());
            Method method = CardGame.class.getDeclaredMethod("loadPack", Path.class);
            method.setAccessible(true);

            try {
                method.invoke(null, path);
                fail("Expected NumberFormatException for strings in pack");
            }catch (InvocationTargetException e) {
                assertTrue(e.getCause() instanceof NumberFormatException);
            }
        } catch (Exception e) {
            e.printStackTrace();
            fail("Unexpected exception: " + e.getMessage());
        }
    }
}
