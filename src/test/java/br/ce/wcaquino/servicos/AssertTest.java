package br.ce.wcaquino.servicos;

import br.ce.wcaquino.entidades.Usuario;
import org.junit.Assert;
import org.junit.Test;

public class AssertTest {

    @Test
    public void test() {
        Assert.assertTrue(true);
        Assert.assertFalse(false);

        Assert.assertEquals(1, 1);
        Assert.assertEquals("teste", "teste");
        Assert.assertEquals(null, null);
        Assert.assertEquals(0.51400, 0.51324, 0.01);
        Assert.assertEquals(Math.PI, 3.14, 0.01);
        Assert.assertNotEquals(1, 2);

        int i = 5;
        Integer i2 = 5;
        Assert.assertEquals(i, i2.intValue());
        Assert.assertEquals(Integer.valueOf(i), i2);

        Assert.assertEquals("bola", "bola");
        Assert.assertTrue("bola".equalsIgnoreCase("Bola"));
        Assert.assertTrue("bola".startsWith("bo"));

        Usuario u1 = new Usuario("William");
        Usuario u2 = new Usuario("William");
        Assert.assertEquals(u1, u2);

        Assert.assertSame(u2, u2);

        Usuario u3 = null;
        Assert.assertNull(u3);
    }
}
