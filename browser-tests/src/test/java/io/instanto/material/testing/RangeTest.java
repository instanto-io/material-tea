package io.instanto.material.testing;

import static org.junit.Assert.*;

import com.microsoft.playwright.*;
import org.junit.Test;

/** The range must keep Materialize's indicator aligned with the native slider thumb. */
public class RangeTest {
  @Test
  public void dragKeepsOneThumbThatFollowsThePointer() throws Exception {
    BaselineTest.verify(
        "showcase-teavm",
        "/#!errors",
        page -> {
          page.waitForSelector("body[data-showcase-page=errors][data-showcase-state=rendered]");
          Locator section = page.locator("#range");
          section.scrollIntoViewIfNeeded();
          Locator field = section.locator(".range-field");
          Locator input = section.locator("input[type=range]");
          Locator thumbs = section.locator(".range-field .thumb");
          // Loading #!errors directly builds the view before Materialize's ready
          // callback. The slider must still have only the widget's own thumb.
          assertEquals(1, thumbs.count());

          com.microsoft.playwright.options.BoundingBox box = field.boundingBox();
          double y = box.y + box.height / 2;
          page.mouse().move(box.x + 2, y);
          page.mouse().down();
          double previous = -1;
          for (int step = 1; step <= 10; step++) {
            page.mouse()
                .move(box.x + box.width * step / 10.0, y, new Mouse.MoveOptions().setSteps(2));
            page.waitForTimeout(40);
            Locator active = section.locator(".range-field .thumb.active");
            assertEquals("one indicator while sliding", 1, active.count());
            double left =
                ((Number) active.evaluate("element => parseFloat(element.style.left)"))
                    .doubleValue();
            assertTrue("knob stays in the gutter", left >= 0 && left <= box.width + 0.5);
            assertTrue("knob follows the pointer", left >= previous);
            previous = left;
            double value = Double.parseDouble(input.inputValue());
            double expected = box.x + box.width * value / 100.0;
            com.microsoft.playwright.options.BoundingBox thumb = active.boundingBox();
            double centre = thumb.x + thumb.width / 2;
            assertTrue("indicator aligns with the native thumb", Math.abs(centre - expected) <= 23);
          }
          page.mouse().up();
          page.waitForTimeout(200);
          assertEquals("100", input.inputValue());
          assertEquals(1, thumbs.count());
        });
  }
}
