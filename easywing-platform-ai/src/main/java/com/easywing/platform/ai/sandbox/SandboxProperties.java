package com.easywing.platform.ai.sandbox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 代码沙箱配置（PRD 4.3）。
 * <p>
 * 绑定 {@code easywing.ai.sandbox.*}，用于「执行超时与资源配额可配置」。
 * 支持两种隔离模式：
 * <ul>
 *   <li>{@code process}（默认）：{@link ProcessBuilder} 子进程 + 临时目录，无内核级边界；</li>
 *   <li>{@code docker}：每语言一个官方镜像，通过 {@code docker run} 施加
 *       网络断开、内存/CPU/PID 限额与能力剥离等强制约束。</li>
 * </ul>
 * {@code mode=docker} 时若 Docker 不可用会直接拒绝执行，不会静默回退到 process 模式。
 *
 * @author EasyWing Team
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "easywing.ai.sandbox")
public class SandboxProperties {

    /** 隔离模式：process（开发）或 docker（生产，容器隔离）。 */
    private String mode = "process";

    /** 单次执行超时（毫秒）。 */
    private long maxExecutionTime = 10000;

    /** 内存上限（MB）；docker 模式通过 {@code --memory} 强制执行。 */
    private int maxMemoryMB = 512;

    /** 单路输出（stdout/stderr）字节上限。 */
    private int maxOutputSize = 10240;

    /** 是否允许网络访问，默认关闭以满足 PRD 的网络隔离要求。 */
    private boolean allowNetworkAccess = false;

    /** 是否允许文件系统访问，默认关闭；开启后可跑含文件读写的示例。 */
    private boolean allowFileSystemAccess = false;

    /** 单次请求允许的上传文件数量上限。 */
    private int maxInputFiles = 8;

    /** 单个上传文件大小上限（字节）。 */
    private long maxInputFileSize = 1024 * 1024;

    /** 上传文件总大小上限（字节）。 */
    private long maxInputTotalBytes = 2 * 1024 * 1024;

    /** 单次执行返回的结果文件数量上限。 */
    private int maxOutputFiles = 16;

    /** 单个结果文件大小上限（字节），超出部分截断。 */
    private long maxOutputFileSize = 1024 * 1024;

    /** 结果文件总大小上限（字节）。 */
    private long maxOutputTotalBytes = 2 * 1024 * 1024;

    /** {@code mode=docker} 时的容器参数。 */
    private Docker docker = new Docker();

    /**
     * Docker 容器隔离参数。
     */
    @Data
    public static class Docker {

        /** docker 可执行文件；改用 podman 时配置为 {@code podman}。 */
        private String binary = "docker";

        /** 未命中 {@link #images} 时的兜底镜像。 */
        private String image = "alpine:3.20";

        /**
         * 语言到镜像的映射，可覆盖内置的官方镜像默认值
         * （python/node/temurin/golang/gcc/php/rust）。
         * 生产环境建议指向内部已加固的镜像仓库。
         */
        private Map<String, String> images = new HashMap<>();

        /** 允许联网时接入的网络；默认关闭网络时固定使用 {@code none}。 */
        private String network = "bridge";

        /** CPU 配额（核数），传给 {@code --cpus}。 */
        private double cpus = 0.5;

        /** 进程数上限，传给 {@code --pids-limit}，防 fork 炸弹。 */
        private int pidsLimit = 100;

        /**
         * 容器内运行用户，传给 {@code --user}。
         * 留空表示沿用镜像默认用户；配置为 {@code nobody} 时需保证工作目录可写。
         */
        private String user = "";

        /** 是否以只读根文件系统运行（{@code --read-only}）。 */
        private boolean readOnlyRootfs = false;

        /** 只读根文件系统下额外可写的 tmpfs，形如 {@code /root/.cache:rw,size=128m}。 */
        private List<String> extraTmpfs = List.of();

        /** 镜像本地缺失时自动拉取的超时（毫秒）。 */
        private long pullTimeoutMs = 300000;

        /**
         * 首次执行某镜像时追加到整体超时上的宽限（毫秒），用于覆盖镜像拉取耗时。
         * 镜像已就绪（含启动预热）后该宽限不再叠加，执行超时恢复为配置值。
         */
        private long pullGraceMs = 120000;

        /** 是否在服务启动时后台预热内置默认镜像。 */
        private boolean warmImagesOnStartup = true;

        /** 传递给 {@code docker run} 的额外参数（高级用法，慎用）。 */
        private List<String> extraArgs = List.of();
    }
}
