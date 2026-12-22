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
package com.mcxcc303.hdsl.harness;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@NotNullByDefault
public final class DshPresetCatalog {
	private static final @Unmodifiable List<DshPreset> BUILTIN = List.of(
			DshPreset.optionalPinnedToHarness("subagent-codex",
			                                  "dsh.install.preset.subagent_codex.name",
			                                  "@deepseek-ai/dsh-subagent-codex",
			                                  "dsh.install.preset.subagent_codex.description"),
			DshPreset.optionalPinnedToHarness("subagent-claude-code",
			                                  "dsh.install.preset.subagent_claude_code.name",
			                                  "@deepseek-ai/dsh-subagent-claude-code",
			                                  "dsh.install.preset.subagent_claude_code.description"),
			DshPreset.recommended("dshmarket",
			                      "dsh.install.preset.dshmarket.name",
			                      "dshmarket",
			                      "dsh.install.preset.dshmarket.description"));

	private DshPresetCatalog() {
	}

	public static @Unmodifiable List<DshPreset> builtin() {
		return BUILTIN;
	}

	public static @Unmodifiable List<DshPreset> recommended() {
		return BUILTIN.stream().filter(DshPreset::recommended).toList();
	}
}
