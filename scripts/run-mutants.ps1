# ============================================================
#  Батч 5. Внесение дефектов (мутантов) и проверка, что тесты их ловят.
#
#  Для каждого мутанта:
#    1) в SinglyLinkedList.kt применяется замена (дефект);
#    2) сохраняется git diff -> docs/mutants/<id>.patch;
#    3) запускается scripts\gradlew-ascii.cmd test -> docs/mutants/<id>.txt;
#    4) файл восстанавливается из исходного текста (в памяти);
#    5) в итоговую таблицу пишется pass/fail и признак «мутант убит».
#
#  Запуск:  powershell -ExecutionPolicy Bypass -File scripts\run-mutants.ps1
#           powershell -ExecutionPolicy Bypass -File scripts\run-mutants.ps1 -Only G1
#  Результат: docs\mutants\summary.md + логи и патчи по каждому мутанту.
# ============================================================
param([string]$Only = '')

$ErrorActionPreference = 'Stop'

$project = Split-Path -Parent $PSScriptRoot
$target = Join-Path $project 'src\main\kotlin\com\example\lab3_kitpo\list\SinglyLinkedList.kt'
$outDir = Join-Path $project 'docs\mutants'
New-Item -ItemType Directory -Force -Path $outDir | Out-Null
$utf8 = New-Object System.Text.UTF8Encoding($false)
$original = [System.IO.File]::ReadAllText($target, $utf8)
$gradle = Join-Path $project 'scripts\gradlew-ascii.cmd'

$mutants = @(
    @{ id = 'S1'; stage = 'структурный';   desc = 'compare(left,right) <= 0 заменить на < 0 (теряется устойчивость)'
       old = 'comp.compare(left.data, right.data) <= 0'; new = 'comp.compare(left.data, right.data) < 0' },
    @{ id = 'S2'; stage = 'структурный';   desc = 'удалить дописывание остатка подсписка (append(rest))'
       old = '        if (rest != null) append(rest)'; new = '        // MUTANT S2: остаток подсписка теряется' },
    @{ id = 'S3'; stage = 'структурный';   desc = 'в middle шаг указателя fast сделать одинарным (деление не пополам)'
       old = 'fast = fast.next!!.next'; new = 'fast = fast.next' },
    @{ id = 'F1'; stage = 'функциональный'; desc = 'инвертировать сравнение: <= 0 заменить на >= 0 (обратный порядок)'
       old = 'comp.compare(left.data, right.data) <= 0'; new = 'comp.compare(left.data, right.data) >= 0' },
    @{ id = 'F2'; stage = 'функциональный'; desc = 'не сохранять результат слияния в head'
       old = 'head = mergeSort(head, comp)'; new = 'mergeSort(head, comp)' },
    @{ id = 'F3'; stage = 'функциональный'; desc = 'в mergeSort возвращать только правую половину (потеря элементов)'
       old = 'return merge(leftSorted, rightSorted, comp)'; new = 'return rightSorted' },
    @{ id = 'G1'; stage = 'полупрозрачный'; desc = 'не пересчитывать tail после сортировки'
       old = '        tail = last'; new = '        // MUTANT G1: tail не обновляется' },
    @{ id = 'G2'; stage = 'полупрозрачный'; desc = 'перепутать аргументы компаратора (right, left)'
       old = 'comp.compare(left.data, right.data)'; new = 'comp.compare(right.data, left.data)' },
    @{ id = 'G3'; stage = 'полупрозрачный'; desc = 'rest = left ?: right заменить на rest = left (потеря правого хвоста)'
       old = 'val rest = left ?: right'; new = 'val rest = left' }
)

$summary = New-Object System.Collections.Generic.List[string]
$summary.Add('# Батч 5. Внесение дефектов: результаты прогонов')
$summary.Add('')
$summary.Add('| id | этап | дефект | тестов прошло | тестов упало | сборка | мутант |')
$summary.Add('|---|---|---|---|---|---|---|')

foreach ($m in $mutants) {
    if ($Only -and $m.id -ne $Only) { continue }
    if (-not $original.Contains($m.old)) {
        Write-Output ("SKIP " + $m.id + ": не найден фрагмент для замены")
        continue
    }

    $mutated = $original.Replace($m.old, $m.new)
    [System.IO.File]::WriteAllText($target, $mutated, $utf8)

    $patchFile = Join-Path $outDir ($m.id + '.patch')
    $diff = (& git -C $project --no-pager diff -- src/main/kotlin/com/example/lab3_kitpo/list/SinglyLinkedList.kt) 2>&1
    [System.IO.File]::WriteAllLines($patchFile, [string[]]$diff, $utf8)

    $logFile = Join-Path $outDir ($m.id + '.txt')
    Start-Process -FilePath 'cmd.exe' -Wait -NoNewWindow -WorkingDirectory $project `
        -ArgumentList '/c', "call `"$gradle`" test > `"$logFile`" 2>&1"

    [System.IO.File]::WriteAllText($target, $original, $utf8)

    $lines = Get-Content $logFile -Encoding UTF8
    # Считаем только строки результатов тестов ("<класс> > <тест> PASSED|FAILED|SKIPPED"):
    # служебные строки Gradle ("> Task :test FAILED", "BUILD FAILED", "54 tests completed, N failed")
    # в подсчёт попадать не должны.
    $passed = ($lines | Where-Object { $_ -match ' PASSED$' }).Count
    $failed = ($lines | Where-Object {
            $_ -match ' FAILED$' -and $_ -notmatch 'tests completed' -and $_ -notmatch '^(\s*> Task|BUILD)' }).Count
    $ok = ($lines | Select-String -Pattern 'BUILD SUCCESSFUL').Count -gt 0

    $header = @()
    $header += 'МУТАНТ ' + $m.id + ' (' + $m.stage + '): ' + $m.desc
    $header += 'Замена: ' + $m.old.Replace("`n", ' | ')
    $header += 'Новое : ' + $m.new.Replace("`n", ' | ')
    $header += 'Результат: пройдено=' + $passed + ', упало=' + $failed + ', сборка=' + $(if ($ok) { 'SUCCESSFUL' } else { 'FAILED' })
    $header += '=' * 70
    $header += ''
    [System.IO.File]::WriteAllLines($logFile, [string[]]($header + $lines), $utf8)

    $killed = if ($ok) { 'ВЫЖИЛ (не обнаружен)' } else { 'убит' }
    $summary.Add('| ' + $m.id + ' | ' + $m.stage + ' | ' + $m.desc + ' | ' + $passed + ' | ' + $failed + ' | ' + $(if ($ok) { 'SUCCESSFUL' } else { 'FAILED' }) + ' | ' + $killed + ' |')
    Write-Output ($m.id + ': passed=' + $passed + ' failed=' + $failed + ' build=' + $(if ($ok) { 'SUCCESSFUL' } else { 'FAILED' }))
}

[System.IO.File]::WriteAllLines((Join-Path $outDir 'summary.md'), [string[]]$summary, $utf8)
Write-Output 'ИТОГО: см. docs\mutants\summary.md'
Write-Output ('исходный файл восстановлен: ' + ([System.IO.File]::ReadAllText($target, $utf8) -eq $original))
