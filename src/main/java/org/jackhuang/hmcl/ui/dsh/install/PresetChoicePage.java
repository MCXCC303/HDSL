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

import com.mcxcc303.hdsl.harness.DshPackageRegistry;
import com.mcxcc303.hdsl.harness.DshPreset;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jackhuang.hmcl.ui.Controllers;
import org.jackhuang.hmcl.ui.construct.MessageDialogPane.MessageType;
import org.jackhuang.hmcl.ui.construct.TwoLineListItem;
import org.jackhuang.hmcl.ui.dsh.PluginVersionList;
import org.jackhuang.hmcl.ui.wizard.WizardController;
import org.jackhuang.hmcl.ui.wizard.WizardPage;
import org.jackhuang.hmcl.util.SettingsMap;
import org.jetbrains.annotations.NotNullByDefault;

import static org.jackhuang.hmcl.util.i18n.I18n.i18n;

@NotNullByDefault
public final class PresetChoicePage extends VBox implements WizardPage {
	private final WizardController controller;
	private final DshPreset preset;

	public PresetChoicePage(WizardController controller, DshPreset preset) {
		this.controller = controller;
		this.preset = preset;

		setPadding(new Insets(10));

		PluginVersionList versions = new PluginVersionList(DshPackageRegistry.packageNameOf(preset.spec()),
		                                                   null,
		                                                   null,
		                                                   this::choose,
		                                                   this::choose);
		getChildren().addAll(buildHeader(), versions);
		VBox.setMargin(versions, new Insets(10, 0, 0, 0));
		VBox.setVgrow(versions, Priority.ALWAYS);

		// Judged against the harness the previous page chose, which is not installed yet.
		SettingsMap settings = controller.getSettings();
		String chosen = DshInstallWizardProvider.presetChoices(settings).get(preset.id());
		versions.refresh(null,
		                 settings.get(DshInstallWizardProvider.VERSION),
		                 chosen == null || chosen.isBlank() ? null : chosen);
	}

	// The header mirrors the card PluginDetailPage shows for a plugin.
	private Node buildHeader() {
		BorderPane card = new BorderPane();
		card.getStyleClass().add("card");
		card.setPadding(new Insets(10));

		Node icon = PluginCard.presetIcon(preset);
		icon.setMouseTransparent(true);
		icon.getStyleClass().add("installer-item-image");
		StackPane iconBox = new StackPane(icon);
		iconBox.setPadding(new Insets(0, 10, 0, 0));
		card.setLeft(iconBox);

		TwoLineListItem content = new TwoLineListItem();
		content.setTitle(i18n(preset.name()));
		content.setSubtitle(i18n(preset.description()));
		card.setCenter(content);

		return card;
	}

	private void choose(String version) {
		String harnessVersion = controller.getSettings().get(DshInstallWizardProvider.VERSION);
		if (preset.pinnedToHarness() && harnessVersion != null && !harnessVersion.isBlank()
				&& !version.equals(harnessVersion)) {
			Controllers.confirm(i18n("dsh.install.plugin.departure.hint", version, harnessVersion),
			                   i18n("dsh.install.plugin.departure"),
			                   MessageType.WARNING,
			                   () -> storeChoice(version),
			                   null);
			return;
		}
		storeChoice(version);
	}

	private void storeChoice(String version) {
		DshInstallWizardProvider.presetChoices(controller.getSettings()).put(preset.id(), version);
		controller.onPrev(false);
	}

	@Override
	public void onNavigate(SettingsMap settings) {
		// Reaching this page again means returning from it; nothing to refresh.
	}

	@Override
	public String getTitle() {
		return i18n("dsh.install.plugin.choose");
	}
}
