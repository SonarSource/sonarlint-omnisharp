/*
 * SonarOmnisharp
 * Copyright (C) SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonarsource.sonarlint.omnisharp;

public final class OmnisharpPluginConstants {

  public static final String PLUGIN_KEY = "omnisharp";

  /** Resource path of the .NET 6 OmniSharp distribution, relative to the plugin ZIP {@code resources/} directory. */
  public static final String NET6_DISTRIBUTION = "omnisharp-net6.0.zip";

  /** Resource path of the Mono OmniSharp distribution, relative to the plugin ZIP {@code resources/} directory. */
  public static final String MONO_DISTRIBUTION = "omnisharp-mono.zip";

  /** Resource path of the .NET Framework 4.7.2 OmniSharp distribution, relative to the plugin ZIP {@code resources/} directory. */
  public static final String NET472_DISTRIBUTION = "omnisharp-net472.zip";

  static final String LANGUAGE_KEY = "cs";
  static final String RAZOR_EXTENSION = "razor";
  static final String LANGUAGE_NAME = "C#";

  static final String REPOSITORY_KEY = "csharpsquid";

  private OmnisharpPluginConstants() {
    // Static stuff only
  }
}
