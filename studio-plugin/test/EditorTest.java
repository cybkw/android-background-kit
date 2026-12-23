import com.intellij.testFramework.fixtures.BasePlatformTestCase;
import com.intellij.codeInsight.completion.*;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.openapi.extensions.LoadingOrder;
import com.intellij.codeInsight.lookup.Lookup;
import java.util.Arrays;

public class EditorTest extends BasePlatformTestCase {
    private void installForTest() {
        var descriptor = PluginManagerCore.getPlugin(PluginManagerCore.CORE_ID);
        var ep = new CompletionContributorEP("XML", "dev.backgroundkit.BlCompletion", descriptor);
        CompletionContributor.EP.getPoint().registerExtension(ep, LoadingOrder.FIRST, getTestRootDisposable());
    }

    private void check(String tag, String namespace, String typed) {
        installForTest();
        String xml = "<" + tag + " xmlns:" + namespace + "=\"http://schemas.android.com/apk/res-auto\" ";
        myFixture.configureFromExistingVirtualFile(myFixture.addFileToProject("res/layout/probe.xml", xml + typed + "<caret> />").getVirtualFile());
        var items = myFixture.completeBasic();
        assertNotNull("Expected multiple suggestions", items);
        System.out.println(tag + " " + typed + " -> " + items.length);
        var solid = Arrays.stream(items).filter(it -> it.getLookupString().equals("bl_solid_color")).findFirst().orElseThrow();
        myFixture.getLookup().setCurrentItem(solid);
        myFixture.finishLookup(Lookup.NORMAL_SELECT_CHAR);
        myFixture.checkResult(xml + namespace + ":bl_solid_color=\"<caret>\" />");
    }
    public void testShorthand() { check("TextView", "app", "bl:"); }
    public void testWrongNamespace() {
        installForTest();
        myFixture.configureFromExistingVirtualFile(myFixture.addFileToProject("res/layout/other.xml",
            "<TextView xmlns:bl=\"urn:other\" bl:bl_so<caret> />").getVirtualFile());
        var items = myFixture.completeBasic();
        assertTrue(items == null || Arrays.stream(items).noneMatch(it -> it.getLookupString().startsWith("bl_")));
        assertFalse(myFixture.getEditor().getDocument().getText().contains("bl_solid_color"));
    }
    public void testNative() { check("TextView", "bl", "bl:"); }
    public void testCompat() { check("com.noober.background.view.BLTextView", "app", "app:bl_"); }
    public void testPartial() { check("LinearLayout", "bl", "bl:bl_s"); }
}
