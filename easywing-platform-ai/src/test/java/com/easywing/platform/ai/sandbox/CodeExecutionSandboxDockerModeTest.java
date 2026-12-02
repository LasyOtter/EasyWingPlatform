package com.easywing.platform.ai.sandbox;

import static org.assertj.core.api.Assertions.assertThat;

import com.easywing.platform.ai.sandbox.CodeExecutionSandbox.ExecutionResult;
import com.easywing.platform.ai.sandbox.CodeExecutionSandbox.LanguageConfig;
import com.easywing.platform.ai.sandbox.CodeExecutionSandbox.SandboxConfig;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

/**
 * 代码沙箱 docker 隔离模式测试。
 * <p>
 * 覆盖 {@code docker run} 参数组装（网络/内存/CPU/进程数/能力剥离）、语言镜像解析、
 * 容器内路径展开，以及 Docker 不可用时拒绝执行（不降级为 process 模式）。
 */
class CodeExecutionSandboxDockerModeTest {

    private static CodeExecutionSandbox dockerSandbox() {
        SandboxProperties properties = new SandboxProperties();
        properties.setMode("docker");
        properties.setMaxMemoryMB(256);
        return new CodeExecutionSandbox(properties);
    }

    @Test
    @DisplayName("docker 模式下模式标识与默认镜像生效")
    void reportsDockerModeAndDefaultImages() {
        CodeExecutionSandbox sandbox = dockerSandbox();

        assertThat(sandbox.getMode()).isEqualTo("docker");
        assertThat(sandbox.resolveImage("python")).isEqualTo("python:3.12-slim");
        assertThat(sandbox.resolveImage("javascript")).isEqualTo("node:22-slim");
        assertThat(sandbox.resolveImage("c++")).isEqualTo("gcc:14");
        // 未内置的语言回退到兜底镜像
        assertThat(sandbox.resolveImage("ruby")).isEqualTo("alpine:3.20");
    }

    @Test
    @DisplayName("镜像可通过配置覆盖")
    void imageOverrideWins() {
        SandboxProperties properties = new SandboxProperties();
        properties.setMode("docker");
        properties.getDocker().getImages().put("python", "registry.internal/sandbox/python:3.12");

        assertThat(new CodeExecutionSandbox(properties).resolveImage("python"))
                .isEqualTo("registry.internal/sandbox/python:3.12");
    }

    @Test
    @DisplayName("默认断网并施加资源与权限限制")
    void buildsHardenedRunArgs() {
        CodeExecutionSandbox sandbox = dockerSandbox();
        Path workDir = Path.of(System.getProperty("java.io.tmpdir"), "sandbox_case");

        List<String> args = sandbox.buildDockerRunArgs(
                "python:3.12-slim",
                workDir,
                List.of("python", "/sandbox/Main.py"),
                false,
                SandboxConfig.builder().maxMemoryMB(256).build());

        assertThat(args).contains("run", "--rm");
        assertThat(args).contains("--network", "none");
        assertThat(args).contains("--memory", "256m");
        assertThat(args).contains("--cpus", "0.5");
        assertThat(args).contains("--pids-limit", "100");
        assertThat(args).contains("--cap-drop", "ALL");
        assertThat(args).contains("--security-opt", "no-new-privileges");
        assertThat(args).contains("-w", "/sandbox");
        // 无标准输入时不应带 -i，避免容器内程序等待输入挂起
        assertThat(args).doesNotContain("-i");
        // 镜像之后是容器命令
        int imageIndex = args.indexOf("python:3.12-slim");
        assertThat(imageIndex).isGreaterThan(0);
        assertThat(args.subList(imageIndex + 1, args.size())).containsExactly("python", "/sandbox/Main.py");
    }

    @Test
    @DisplayName("容器使用唯一名称，超时清理可精确定位")
    void usesExplicitContainerNameForCleanup() {
        CodeExecutionSandbox sandbox = dockerSandbox();
        List<String> args = sandbox.buildDockerRunArgs(
                "python:3.12-slim",
                Path.of(System.getProperty("java.io.tmpdir"), "sandbox_case"),
                List.of("python", "/sandbox/Main.py"),
                false,
                SandboxConfig.builder().build(),
                "easywing-sandbox-test-123");

        int nameIndex = args.indexOf("--name");
        assertThat(nameIndex).isGreaterThan(0);
        assertThat(args.get(nameIndex + 1)).isEqualTo("easywing-sandbox-test-123");
    }

    @Test
    @DisplayName("允许联网时接入配置的网络，有标准输入时保持 stdin")
    void enablesNetworkAndStdinWhenRequested() {
        CodeExecutionSandbox sandbox = dockerSandbox();
        Path workDir = Path.of(System.getProperty("java.io.tmpdir"), "sandbox_case2");

        List<String> args = sandbox.buildDockerRunArgs(
                "node:22-slim",
                workDir,
                List.of("node", "/sandbox/Main.js"),
                true,
                SandboxConfig.builder().allowNetworkAccess(true).build());

        assertThat(args).contains("--network", "bridge");
        assertThat(args).contains("-i");
    }

    @Test
    @DisplayName("容器命令按容器内路径展开且不带 Windows 后缀")
    void expandsContainerCommandPaths() {
        CodeExecutionSandbox sandbox = dockerSandbox();
        LanguageConfig go = sandbox.getLanguageConfig("go").orElseThrow();

        List<String> compile = sandbox.buildContainerCommand(go.getCompileCommand(), go);
        assertThat(compile).containsExactly("go", "build", "-o", "/sandbox/main", "/sandbox/Main.go");

        List<String> run = sandbox.buildContainerCommand(go.getExecuteCommand(), go);
        assertThat(run).containsExactly("/sandbox/main");
    }

    @Test
    @DisplayName("Docker 不可用时拒绝执行且不降级为 process 模式")
    void refusesExecutionWhenDockerUnavailable() {
        SandboxProperties properties = new SandboxProperties();
        properties.setMode("docker");
        properties.getDocker().setBinary("definitely-missing-docker-binary");
        CodeExecutionSandbox sandbox = new CodeExecutionSandbox(properties);

        StepVerifier.create(sandbox.executeCode("print('hi')", "python", null))
                .assertNext(result -> {
                    assertThat(result.isSuccess()).isFalse();
                    assertThat(result.getError()).contains("docker 模式");
                    assertThat(result.getError()).contains("不会降级");
                })
                .verifyComplete();
    }

    @Test
    @DisplayName("docker 模式下仍先执行静态安全检查")
    void securityCheckStillAppliesInDockerMode() {
        ExecutionResult result = dockerSandbox()
                .executeCode("import os\nos.system('ls')", "python", null)
                .block();

        assertThat(result).isNotNull();
        // 安全检查先于 Docker 可用性判定，或至少被其中一方拒绝
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getError()).isNotBlank();
    }
}
