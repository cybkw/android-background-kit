import com.android.resources.aar.AarSourceResourceRepository;
import com.android.tools.dom.attrs.AttributeDefinitionsImpl;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

// 使用本机 Studio 的资源仓库和属性解析器，检查实际 AAR，不依赖 IDE 用户设置。
public final class StudioCheck {
    public static void main(String[] args) {
        var repo = AarSourceResourceRepository.create(Path.of(args[0]).toAbsolutePath(), "kit");
        var definitions = AttributeDefinitionsImpl.create(AttributeDefinitionsImpl.parseFrameworkFiles(), repo);
        boolean valid = true;
        for (var name : List.of("BLTextView", "BLLinearLayout", "BLConstraintLayout", "BLView",
                "BLRadioButton", "AppCompatTextView", "ConstraintLayout")) {
            var group = definitions.getStyleableByName(name);
            var attrs = group == null ? List.<String>of() :
                    group.getAttributes().stream().map(a -> a.getName()).toList();
            System.out.println(name + " -> " + attrs.size());
            valid &= attrs.containsAll(List.of("bl_corners_radius", "bl_solid_color", "bl_stroke_width"));
            valid &= attrs.contains("bl_enabled_textColor") == (name.endsWith("TextView") || name.equals("BLRadioButton"));
        }
        var shape = definitions.getAttrDefByName("bl_shape");
        valid &= shape != null && Arrays.asList(shape.getValues()).contains("oval");
        if (!valid) throw new AssertionError("Missing XML completion metadata");
    }
}
