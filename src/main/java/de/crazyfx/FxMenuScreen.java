package de.crazyfx;

import java.util.ArrayList;
import java.util.List;

import de.crazyfx.fx.EffectManager;
import de.crazyfx.fx.FxEffect;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Das Extra-Menü, in dem die Effekte an- und ausgeschaltet werden. */
public class FxMenuScreen extends Screen {
	private static final int BUTTON_W = 220;
	private static final int BUTTON_H = 20;
	private static final int GAP = 24;

	private final List<Button> effectButtons = new ArrayList<>();
	private Button intensityButton;

	public FxMenuScreen() {
		super(Component.translatable("crazyfx.menu.title"));
	}

	@Override
	protected void init() {
		effectButtons.clear();

		int x = this.width / 2 - BUTTON_W / 2;
		int y = this.height / 2 - 70;

		for (FxEffect effect : EffectManager.EFFECTS) {
			Button b = Button.builder(effectLabel(effect), btn -> {
				effect.toggle();
				btn.setMessage(effectLabel(effect));
			}).bounds(x, y, BUTTON_W, BUTTON_H).build();
			this.addRenderableWidget(b);
			effectButtons.add(b);
			y += GAP;
		}

		y += 6;
		intensityButton = Button.builder(intensityLabel(), btn -> {
			EffectManager.cycleIntensity();
			btn.setMessage(intensityLabel());
		}).bounds(x, y, BUTTON_W, BUTTON_H).build();
		this.addRenderableWidget(intensityButton);
		y += GAP;

		this.addRenderableWidget(Button.builder(Component.translatable("crazyfx.menu.all_off"), btn -> {
			EffectManager.disableAll();
			for (int i = 0; i < effectButtons.size(); i++) {
				effectButtons.get(i).setMessage(effectLabel(EffectManager.EFFECTS.get(i)));
			}
		}).bounds(x, y, BUTTON_W, BUTTON_H).build());
		y += GAP + 6;

		this.addRenderableWidget(Button.builder(Component.translatable("crazyfx.menu.close"), btn -> this.onClose())
				.bounds(x, y, BUTTON_W, BUTTON_H).build());
	}

	private static Component effectLabel(FxEffect effect) {
		Component state = Component.translatable(effect.isEnabled() ? "crazyfx.menu.on" : "crazyfx.menu.off");
		return Component.translatable(effect.translationKey()).append(": ").append(state);
	}

	private static Component intensityLabel() {
		return Component.translatable("crazyfx.menu.intensity").append(": ")
				.append(Component.translatable("crazyfx.menu.intensity." + EffectManager.intensity()));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		String title = this.title.getString();
		graphics.text(this.font, title, this.width / 2 - this.font.width(title) / 2,
				this.height / 2 - 100, 0xFFFFFFFF, true);

		String hint = Component.translatable("crazyfx.menu.hint").getString();
		graphics.text(this.font, hint, this.width / 2 - this.font.width(hint) / 2,
				this.height / 2 + 100, 0xFFAAAAAA, true);
	}

	/** Spiel nicht pausieren, damit man die Effekte direkt weiter sieht. */
	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
