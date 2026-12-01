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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import org.sonar.api.scanner.ResourceFetcher;
import org.sonar.api.utils.System2;
import org.sonarsource.api.sonarlint.SonarLintSide;
import org.sonarsource.sonarlint.plugin.api.SonarLintRuntime;

@SonarLintSide(lifespan = SonarLintSide.MODULE)
public class OmnisharpCommandBuilder {

  private final System2 system2;
  private final SonarLintRuntime sonarLintRuntime;
  private final OmnisharpServicesExtractor servicesExtractor;
  private final ResourceFetcher resourceFetcher;

  public OmnisharpCommandBuilder(System2 system2, OmnisharpServicesExtractor servicesExtractor, SonarLintRuntime sonarLintRuntime, ResourceFetcher resourceFetcher) {
    this.system2 = system2;
    this.servicesExtractor = servicesExtractor;
    this.sonarLintRuntime = sonarLintRuntime;
    this.resourceFetcher = resourceFetcher;
  }

  public ProcessBuilder buildNet6(Path projectBaseDir, @Nullable Path dotnetCliPath, @Nullable Path msBuildPath, @Nullable Path solutionPath, boolean loadProjectsOnDemand) {

    List<String> args = new ArrayList<>();
    if (dotnetCliPath != null) {
      args.add(dotnetCliPath.toString());
    } else {
      if (system2.isOsWindows()) {
        args.add("dotnet.exe");
      } else {
        args.add("dotnet");
      }
    }
    args.add(distribution(OmnisharpPluginConstants.NET6_DISTRIBUTION).resolve("OmniSharp.dll").toString());
    return addNet6Arguments(projectBaseDir, msBuildPath, solutionPath, loadProjectsOnDemand, args);
  }

  public ProcessBuilder build(Path projectBaseDir, @Nullable Path monoPath, @Nullable Path msBuildPath, @Nullable Path solutionPath, boolean loadProjectsOnDemand) {
    List<String> args = new ArrayList<>();
    if (system2.isOsWindows()) {
      args.add(distribution(OmnisharpPluginConstants.NET472_DISTRIBUTION).resolve("OmniSharp.exe").toString());
    } else {
      if (monoPath != null) {
        args.add(monoPath.toString());
      } else {
        args.add("mono");
      }
      args.add(distribution(OmnisharpPluginConstants.MONO_DISTRIBUTION).resolve("OmniSharp.exe").toString());
    }
    return addLegacyArguments(projectBaseDir, msBuildPath, solutionPath, loadProjectsOnDemand, args);
  }

  private ProcessBuilder addNet6Arguments(Path projectBaseDir, @Nullable Path msBuildPath, @Nullable Path solutionPath, boolean loadProjectsOnDemand, List<String> args) {
    addHostArguments(args);
    var resolvedSdk = DotNetSdkPathResolver.fromPathHint(msBuildPath);
    if (resolvedSdk.isPresent()) {
      var sdk = resolvedSdk.get();
      args.add("Sdk:Path=" + sdk.path());
      args.add("Sdk:Version=" + sdk.version());
    } else if (msBuildPath != null) {
      args.add("MsBuild:MSBuildOverride:MSBuildPath=" + msBuildPath.toString());
    }
    return addCommonArguments(projectBaseDir, solutionPath, loadProjectsOnDemand, args);
  }

  private ProcessBuilder addLegacyArguments(Path projectBaseDir, @Nullable Path msBuildPath, @Nullable Path solutionPath, boolean loadProjectsOnDemand, List<String> args) {
    addHostArguments(args);
    if (msBuildPath != null) {
      args.add("MsBuild:MSBuildOverride:MSBuildPath=" + msBuildPath.toString());
    }
    return addCommonArguments(projectBaseDir, solutionPath, loadProjectsOnDemand, args);
  }

  private void addHostArguments(List<String> args) {
    args.add("-v");
    if (sonarLintRuntime.getClientPid() != 0) {
      args.add("--hostPID");
      args.add(Long.toString(sonarLintRuntime.getClientPid()));
    }
  }

  private ProcessBuilder addCommonArguments(Path projectBaseDir, @Nullable Path solutionPath, boolean loadProjectsOnDemand, List<String> args) {
    args.add("MsBuild:loadProjectsOnDemand=" + loadProjectsOnDemand);
    args.add("DotNet:enablePackageRestore=false");
    args.add("--encoding");
    args.add("utf-8");
    args.add("-s");
    // OmniSharp 1.39.10 doesn't support .slnx files, so pass the directory instead
    var pathToPass = getPathForOmniSharp(projectBaseDir, solutionPath);
    args.add(pathToPass);
    args.add("--plugin");
    args.add(servicesExtractor.getOmnisharpServicesDllPath().toString());
    return new ProcessBuilder(args);
  }

  private static String getPathForOmniSharp(Path projectBaseDir, @Nullable Path solutionPath) {
    if (solutionPath == null) {
      return projectBaseDir.toString();
    }
    // OmniSharp 1.39.10 only supports .sln and .slnf files, not .slnx
    // When we have a .slnx file, pass the directory instead so OmniSharp can discover projects
    var solutionPathStr = solutionPath.toString();
    if (solutionPathStr.toLowerCase(Locale.getDefault()).endsWith(".slnx")) {
      return solutionPath.getParent() != null ? solutionPath.getParent().toString() : projectBaseDir.toString();
    }
    return solutionPathStr;
  }

  private Path distribution(String resourcePath) {
    return resourceFetcher.fetchAndExtract(OmnisharpPluginConstants.PLUGIN_KEY, resourcePath);
  }

}
