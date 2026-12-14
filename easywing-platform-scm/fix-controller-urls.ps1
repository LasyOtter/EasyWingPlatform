# fix-controller-urls.ps1
# 批量修复骨架控制器乱码 URL：
#   1. 类级乱码：@RequestMapping("/api/v1/i-te-mb-om-he-ad-er") -> /api/v1/item-bom-headers
#      （乱码规律 = 类名小写后首字符单独 + 每 2 字符一段；正确 = camelCase -> kebab-case + 英文复数）
#   2. 详情乱码：@GetMapping("/glm-5.3_common") -> @GetMapping("/{id}")（Put/Delete 同理）
# 用法：pwsh -File fix-controller-urls.ps1 [-WhatIf]
param([switch]$WhatIf)

$ErrorActionPreference = 'Stop'
$root = 'H:\workspace\SCM\EasyWingPlatform\easywing-platform-scm'
$utf8 = [System.Text.UTF8Encoding]::new($false)
$total = 0

function Get-Plural([string]$w) {
    if ($w -match 'ss$') { return $w + 'es' }             # process->processes, cross->crosses
    if ($w -match '(ch|sh|x|z)$') { return $w + 'es' }    # check->checks, batch->batches
    if ($w -match 's$') { return $w }                     # 已复数/缩写：oms/his/ingredients/returns
    if ($w -match '[^aeiou]y$') { return ($w -replace 'y$', 'ies') }
    return $w + 's'
}

# 乱码类级 URL：首段恰 1 个小写字符 + 至少 3 个 1-2 字符段（正常 URL 单词段长 >= 3 不会命中）
$garbleRegex = [regex]'@RequestMapping\("/api/v1/[a-z](?:-[a-z]{1,2}){3,}"\)'

$services = Get-ChildItem $root -Directory | Where-Object { $_.Name -like 'scm-*-service' }
foreach ($svc in $services) {
    $svcShort = $svc.Name -replace '^scm-', '' -replace '-service$', ''
    $ctrlDir = Join-Path $svc.FullName "src\main\java\com\easywing\platform\scm\$svcShort\controller"
    if (-not (Test-Path $ctrlDir)) { continue }
    Get-ChildItem $ctrlDir -Filter '*.java' | Sort-Object Name | ForEach-Object {
        $file = $_.FullName
        $content = [System.IO.File]::ReadAllText($file)
        $clsMatch = [regex]::Match($content, 'public class (\w+)Controller')
        if (-not $clsMatch.Success) { return }
        $cls = $clsMatch.Groups[1].Value
        $kebab = ($cls -creplace '([a-z0-9])([A-Z])', '$1-$2' -creplace '([A-Z]+)([A-Z][a-z])', '$1-$2').ToLower()
        $url = '/api/v1/' + (Get-Plural $kebab)

        $before = $content
        # 1) 类级乱码 URL -> 正确 kebab 复数 URL
        $content = $garbleRegex.Replace($content, { param($m) '@RequestMapping("' + $url + '")' })
        # 2) 详情乱码 -> /{id}
        $content = $content.Replace('/glm-5.3_common', '/{id}')
        if ($content -ne $before) {
            $total++
            if (-not $WhatIf) {
                [System.IO.File]::WriteAllText($file, $content, $utf8)
            }
            Write-Output ("[{0}] {1}  ->  {2}" -f $svc.Name, $_.Name, $url)
        }
    }
}
Write-Output "==== 共修复 $total 个控制器 ===="
