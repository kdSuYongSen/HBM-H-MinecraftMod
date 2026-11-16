package invtweaks.api.container;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Inventory Tweaks 1.7.10 的容器 API。
 *
 * 本 mod 仅在容器类上标注该注解，运行时由 Inventory Tweaks 按全限定名反射读取；
 * 上游把 IT 作为 compileOnly 依赖，这里内联一份等价定义以保持可编译。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ChestContainer {

    boolean showButtons() default true;

    int rowSize() default 9;

    boolean isLargeChest() default false;

    boolean largeChecks() default true;
}
