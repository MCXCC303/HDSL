/*
 * HDSL
 * Copyright (C) 2026  HDSL contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package org.jackhuang.hmcl.ui.dsh.install;

import com.jfoenix.controls.JFXButton;
import com.mcxcc303.hdsl.harness.DshPreset;
import com.mcxcc303.hdsl.instance.DshInstanceIcon;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Skin;
import javafx.scene.control.SkinBase;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jackhuang.hmcl.ui.FXUtils;
import org.jackhuang.hmcl.ui.SVG;
import org.jackhuang.hmcl.ui.SVGContainer;
import org.jackhuang.hmcl.ui.construct.ImageContainer;
import org.jackhuang.hmcl.ui.construct.RipplerContainer;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import static org.jackhuang.hmcl.util.i18n.I18n.i18n;

@NotNullByDefault
public final class PluginCard extends Control {
	private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
	private final DshPreset preset;
	private final BooleanProperty selected = new SimpleBooleanProperty(this, "selected", false);
	private final ObjectProperty<@Nullable Runnable> onConfigure = new SimpleObjectProperty<>(this, "onConfigure");
	private final ObjectProperty<@Nullable String> chosenVersion = new SimpleObjectProperty<>(this, "chosenVersion");
	private final ObjectProperty<@Nullable String> harnessVersion = new SimpleObjectProperty<>(this, "harnessVersion");
	private Runnable onClear = () -> {};

	public PluginCard(DshPreset preset, boolean selected) {
		this.preset = preset;

		getStyleClass().add("installer-item-card");
		this.selected.set(selected);
		this.selected.addListener((observable, oldValue, newValue) -> pseudoClassStateChanged(SELECTED, newValue));
		pseudoClassStateChanged(SELECTED, selected);

		setOnMouseClicked(event -> {
			Runnable action = onConfigure.get();
			if (action != null) {
				action.run();
			}
		});
	}

	public void setOnConfigure(Runnable action) {
		onConfigure.set(action);
	}

	public @Nullable String chosenVersion() {
		return chosenVersion.get();
	}

	public void setChosenVersion(@Nullable String version) {
		chosenVersion.set(version);
		selected.set(version != null);
		pseudoClassStateChanged(SELECTED, version != null);
	}

	public void setHarnessVersion(@Nullable String version) {
		harnessVersion.set(version);
	}

	public DshPreset preset() {
		return preset;
	}

	public boolean isSelected() {
		return selected.get();
	}

	public BooleanProperty selectedProperty() {
		return selected;
	}

	private void clearChosenVersion() {
		setChosenVersion(null);
		onClear.run();
	}

	private void configure() {
		@Nullable Runnable action = onConfigure.get();
		if (action != null) {
			action.run();
		}
	}

	public void setOnClear(Runnable action) {
		onClear = action;
	}

	public ObjectProperty<@Nullable String> chosenVersionProperty() {
		return chosenVersion;
	}

	@Override
	protected Skin<?> createDefaultSkin() {
		return new PluginCardSkin(this);
	}

	/// Builds the icon the installer UI shows for a preset.
	///
	/// @param preset the entry
	/// @return the icon node
	public static Node presetIcon(DshPreset preset) {
		if (preset.id().equals("dshmarket")) {
			ImageContainer picture = new ImageContainer(32);
			picture.setImage(DshInstanceIcon.FABRIC.load());
			return picture;
		}
		return new SVGContainer(iconFor(preset), 32);
	}

	private static SVG iconFor(DshPreset preset) {
		return switch (preset.id()) {
			case "dshmarket" -> SVG.EXTENSION;
			case "better-sidebar", "skin-center" -> SVG.STYLE;
			case "context", "cost-meter" -> SVG.TUNE;
			case "git-graph" -> SVG.FOLDER_COPY;
			case "subagent-codex", "subagent-claude-code", "agent-team" -> SVG.ROCKET_LAUNCH;
			default -> SVG.EXTENSION_FILL;
		};
	}

	private static final class PluginCardSkin extends SkinBase<PluginCard> {
		private PluginCardSkin(PluginCard control) {
			super(control);

			VBox pane = new VBox();
			pane.getStyleClass().add("installer-item");
			pane.pseudoClassStateChanged(PseudoClass.getPseudoClass("card"), true);

			Node icon = presetIcon(control.preset());
			icon.setMouseTransparent(true);
			icon.getStyleClass().add("installer-item-image");
			VBox.setMargin(icon, new Insets(8, 0, 8, 0));
			pane.getChildren().add(icon);

			Label name = new Label(i18n(control.preset().name()));
			name.getStyleClass().add("installer-item-name");
			name.setMouseTransparent(true);
			pane.getChildren().add(name);

			Label status = new Label();
			status.getStyleClass().add("installer-item-status");
			status.setMouseTransparent(true);
			status.textProperty().bind(Bindings.createStringBinding(() -> {
				String version = control.chosenVersion();
				if (version == null) {
					return i18n("dsh.install.plugin.not_installing");
				}
				if (version.isEmpty()) {
					return i18n("dsh.install.plugin.latest");
				}
				if (control.preset().pinnedToHarness() && version.equals(control.harnessVersion.get())) {
					return i18n("dsh.install.plugin.matched", version);
				}
				return version;
			}, control.chosenVersionProperty(), control.harnessVersion));
			pane.getChildren().add(status);

			HBox buttons = new HBox(8);
			buttons.setAlignment(Pos.CENTER);

			JFXButton remove = FXUtils.newToggleButton4(SVG.CLOSE);
			FXUtils.installFastTooltip(remove, i18n("dsh.install.plugin.not_installing"));
			remove.visibleProperty().bind(control.chosenVersionProperty().isNotNull());
			remove.managedProperty().bind(remove.visibleProperty());
			remove.setOnAction(event -> control.clearChosenVersion());

			JFXButton choose = new JFXButton();
			choose.graphicProperty()
			      .bind(Bindings.createObjectBinding(() -> control.chosenVersion() == null
			                                               ? SVG.ARROW_FORWARD.createIcon()
			                                               : SVG.UPDATE.createIcon(), control.chosenVersionProperty()));
			choose.getStyleClass().add("toggle-icon4");
			FXUtils.installFastTooltip(choose, i18n("dsh.install.plugin.choose"));
			choose.setOnAction(event -> control.configure());

			buttons.getChildren().setAll(remove, choose);
			pane.getChildren().add(buttons);

			StackPane wrapper = new StackPane();
			wrapper.getStyleClass().add("installer-item-wrapper");
			wrapper.pseudoClassStateChanged(PseudoClass.getPseudoClass("card"), true);
			wrapper.getChildren().add(new RipplerContainer(pane));

			getChildren().setAll(wrapper);

			FXUtils.onWeakChangeAndOperate(control.widthProperty(),
			                               width -> FXUtils.setLimitHeight(pane, width.doubleValue() * 0.7));
		}
	}
}
