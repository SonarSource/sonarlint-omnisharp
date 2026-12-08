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

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.sonar.api.scanner.ResourceFetcher;
import org.sonar.api.utils.System2;
import org.sonarsource.sonarlint.plugin.api.SonarLintRuntime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OmnisharpCommandBuilderTests {

  OmnisharpCommandBuilder underTest;

  @TempDir
  public Path omnisharpNet6Location;
  @TempDir
  public Path omnisharpMonoLocation;
  @TempDir
  public Path omnisharpWinLocation;
  @TempDir
  public Path omnisharpDllServicesPath;

  private SonarLintRuntime sonarLintRuntime;

  private System2 system2;

  private ResourceFetcher resourceFetcher;

  @BeforeEach
  void prepare() {
    system2 = mock(System2.class);
    OmnisharpServicesExtractor extractor = mock(OmnisharpServicesExtractor.class);
    when(extractor.getOmnisharpServicesDllPath()).thenReturn(omnisharpDllServicesPath);
    sonarLintRuntime = mock(SonarLintRuntime.class);
    resourceFetcher = mock(ResourceFetcher.class);
    when(resourceFetcher.fetchAndExtract(OmnisharpPluginConstants.PLUGIN_KEY, OmnisharpPluginConstants.NET6_DISTRIBUTION)).thenReturn(omnisharpNet6Location);
    when(resourceFetcher.fetchAndExtract(OmnisharpPluginConstants.PLUGIN_KEY, OmnisharpPluginConstants.MONO_DISTRIBUTION)).thenReturn(omnisharpMonoLocation);
    when(resourceFetcher.fetchAndExtract(OmnisharpPluginConstants.PLUGIN_KEY, OmnisharpPluginConstants.NET472_DISTRIBUTION)).thenReturn(omnisharpWinLocation);
    underTest = new OmnisharpCommandBuilder(system2, extractor, sonarLintRuntime, resourceFetcher);
  }

  @Test
  void buildCommandNet6_no_solution_provided_use_basedir(@TempDir Path projectBaseDir) {
    var pb = underTest.buildNet6(projectBaseDir, null, null, null, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_use_provide_dotnet_cli(@TempDir Path projectBaseDir, @TempDir Path dotnetCliPath) {
    var pb = underTest.buildNet6(projectBaseDir, dotnetCliPath, null, null, false);
    assertThat(pb.command()).containsExactly(dotnetCliPath.toString(),
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_use_dotnet_exe_on_windows(@TempDir Path projectBaseDir) {
    when(system2.isOsWindows()).thenReturn(true);

    var pb = underTest.buildNet6(projectBaseDir, null, null, null, false);
    assertThat(pb.command()).containsExactly("dotnet.exe",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_solution_provided(@TempDir Path projectBaseDir, @TempDir Path solutionFile) {
    var pb = underTest.buildNet6(projectBaseDir, null, null, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_pass_client_pid(@TempDir Path projectBaseDir, @TempDir Path solutionFile) {
    when(sonarLintRuntime.getClientPid()).thenReturn(12345L);

    var pb = underTest.buildNet6(projectBaseDir, null, null, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "--hostPID",
      "12345",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_pass_sdk_location_from_linux_package_layout(@TempDir Path projectBaseDir, @TempDir Path solutionFile) {
    var sdkPath = Path.of("/usr/share/dotnet/sdk/8.0.128");
    var pb = underTest.buildNet6(projectBaseDir, null, sdkPath, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "Sdk:Path=" + sdkPath,
      "Sdk:Version=8.0.128",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_pass_sdk_location(@TempDir Path projectBaseDir, @TempDir Path solutionFile) {
    var sdkPath = Path.of("/usr/share/dotnet/sdk/8.0.422");
    var pb = underTest.buildNet6(projectBaseDir, null, sdkPath, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "Sdk:Path=" + sdkPath,
      "Sdk:Version=8.0.422",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_net6_fallback_to_msbuild_location_when_sdk_not_resolvable(@TempDir Path projectBaseDir, @TempDir Path solutionFile, @TempDir Path msbuildPath) {
    var pb = underTest.buildNet6(projectBaseDir, null, msbuildPath, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:MSBuildOverride:MSBuildPath=" + msbuildPath.toString(),
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_net6_passes_sdk_location_for_sdk_10(@TempDir Path projectBaseDir, @TempDir Path solutionFile) {
    var sdk10Path = Path.of("/usr/share/dotnet/sdk/10.0.301");
    var pb = underTest.buildNet6(projectBaseDir, null, sdk10Path, solutionFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "Sdk:Path=" + sdk10Path,
      "Sdk:Version=10.0.301",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_legacy_pass_msbuild_location(@TempDir Path projectBaseDir, @TempDir Path solutionFile, @TempDir Path msbuildPath) {
    when(system2.isOsWindows()).thenReturn(false);

    var pb = underTest.build(projectBaseDir, null, msbuildPath, solutionFile, false);
    assertThat(pb.command()).containsExactly("mono",
      omnisharpMonoLocation.resolve("OmniSharp.exe").toString(),
      "-v",
      "MsBuild:MSBuildOverride:MSBuildPath=" + msbuildPath.toString(),
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_fail_if_distribution_cannot_be_fetched(@TempDir Path projectBaseDir) {
    when(resourceFetcher.fetchAndExtract(OmnisharpPluginConstants.PLUGIN_KEY, OmnisharpPluginConstants.NET6_DISTRIBUTION))
      .thenThrow(new IllegalArgumentException("missing"));

    assertThrows(IllegalArgumentException.class, () -> underTest.buildNet6(projectBaseDir, null, null, null, false));
  }

  @Test
  void buildCommand_use_mono_on_unix(@TempDir Path projectBaseDir) {
    when(system2.isOsWindows()).thenReturn(false);

    var pb = underTest.build(projectBaseDir, null, null, null, false);
    assertThat(pb.command()).containsExactly("mono",
      omnisharpMonoLocation.resolve("OmniSharp.exe").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_use_provide_mono(@TempDir Path projectBaseDir, @TempDir Path monoPath) {
    when(system2.isOsWindows()).thenReturn(false);

    var pb = underTest.build(projectBaseDir, monoPath, null, null, false);
    assertThat(pb.command()).containsExactly(monoPath.toString(),
      omnisharpMonoLocation.resolve("OmniSharp.exe").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_use_win_exe_on_windows(@TempDir Path projectBaseDir) {
    when(system2.isOsWindows()).thenReturn(true);

    var pb = underTest.build(projectBaseDir, null, null, null, false);
    assertThat(pb.command()).containsExactly(omnisharpWinLocation.resolve("OmniSharp.exe").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_load_project_on_demand(@TempDir Path projectBaseDir) {
    var pb = underTest.buildNet6(projectBaseDir, null, null, null, true);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=true",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_slnx_file_uses_directory_instead(@TempDir Path projectBaseDir, @TempDir Path solutionDir) throws Exception {
    var slnxFile = solutionDir.resolve("Solution.slnx");
    Files.createFile(slnxFile);

    var pb = underTest.buildNet6(projectBaseDir, null, null, slnxFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommand_slnx_file_uses_directory_instead(@TempDir Path projectBaseDir, @TempDir Path solutionDir) throws Exception {
    when(system2.isOsWindows()).thenReturn(false);
    var slnxFile = solutionDir.resolve("Solution.slnx");
    Files.createFile(slnxFile);

    var pb = underTest.build(projectBaseDir, null, null, slnxFile, false);
    assertThat(pb.command()).containsExactly("mono",
      omnisharpMonoLocation.resolve("OmniSharp.exe").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      solutionDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_sln_file_still_uses_file_path(@TempDir Path projectBaseDir, @TempDir Path solutionDir) throws Exception {
    var slnFile = solutionDir.resolve("Solution.sln");
    Files.createFile(slnFile);

    var pb = underTest.buildNet6(projectBaseDir, null, null, slnFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      slnFile.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

  @Test
  void buildCommandNet6_slnx_file_with_no_parent_uses_basedir(@TempDir Path projectBaseDir) throws Exception {
    var slnxFile = projectBaseDir.resolve("Solution.slnx");
    Files.createFile(slnxFile);

    var pb = underTest.buildNet6(projectBaseDir, null, null, slnxFile, false);
    assertThat(pb.command()).containsExactly("dotnet",
      omnisharpNet6Location.resolve("OmniSharp.dll").toString(),
      "-v",
      "MsBuild:loadProjectsOnDemand=false",
      "DotNet:enablePackageRestore=false",
      "--encoding",
      "utf-8",
      "-s",
      projectBaseDir.toString(),
      "--plugin",
      omnisharpDllServicesPath.toString());
  }

}
