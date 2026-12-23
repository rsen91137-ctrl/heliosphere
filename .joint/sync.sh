#!/bin/bash
# Works from a Windows BAT under Git for Windows.
set -euo pipefail
export GIT_TERMINAL_PROMPT=0 GCM_INTERACTIVE=never
die() { printf '\n%s\n' "$*" >&2; exit 1; }
action=$1
repo=$2
branch=$3
git check-ref-format --branch "$branch" >/dev/null
url="https://github.com/$repo.git"
[[ $action = pull || $action = push ]] || die "请选择拉取或推送。"
[[ "$(git remote get-url --all origin)" = "$url" && "$(git remote get-url --all --push origin)" = "$url" ]] || die "远程地址与预期不符，已停止。"
[[ "$(git symbolic-ref --quiet --short HEAD)" = "$branch" ]] || die "当前分支与 $branch 不符，已停止。"
for state in MERGE_HEAD CHERRY_PICK_HEAD REVERT_HEAD rebase-apply rebase-merge sequencer BISECT_START index.lock; do
  [[ ! -e "$(git rev-parse --git-path "$state")" ]] || die "Git 另有操作进行中，已停止。"
done
[[ -z "$(git ls-files -u)" ]] || die "请先处理冲突。"
printf '\nGitHub  %s   [%s]\n' "$repo" "$branch"
# Respect an enabled loopback proxy on Windows for this process only.
if [[ -z "${HTTPS_PROXY:-}${https_proxy:-}${ALL_PROXY:-}${all_proxy:-}" ]] && ! git config --get-urlmatch http.proxy "$url" >/dev/null 2>&1 && command -v powershell.exe >/dev/null 2>&1; then
  port=$(powershell.exe -NoProfile -NonInteractive -Command '
    $p = Get-ItemProperty "HKCU:\Software\Microsoft\Windows\CurrentVersion\Internet Settings"
    if ($p.ProxyEnable -and $p.ProxyServer -match "^127\.0\.0\.1:(\d{1,5})$") {
      [Console]::Write($Matches[1])
    }' 2>/dev/null || true)
  if [[ $port =~ ^[0-9]{1,5}$ ]]; then export HTTPS_PROXY="http://127.0.0.1:$port"; fi
fi


git -c http.lowSpeedLimit=300 -c http.lowSpeedTime=60 fetch --no-tags origin "refs/heads/$branch"
base=$(git rev-parse HEAD)
up=$(git rev-parse --verify 'FETCH_HEAD^{commit}')
changes=$(git -c core.quotepath=false status --short --untracked-files=all)
if [[ -n "$changes" ]]; then
  printf '\n文件变更（D 表示删除）\n%s\n' "$changes"
fi
if [[ $action = pull ]]; then
  [[ -z "$changes" ]] || die "本地有修改，未覆盖文件。请先提交或另行保存。"
  git merge --ff-only --no-overwrite-ignore "$up" || die "无法快进，请手动检查分支和文件冲突。"
  if [[ -f .gitattributes ]] && grep -q 'filter=lfs' .gitattributes; then git lfs pull origin; fi
  printf '拉取完成。还有 %s 个本地提交未推送。\n' "$(git rev-list --count "$up..HEAD")"
  exit 0
fi
git merge-base --is-ancestor "$up" HEAD || die "远程有新提交。请先保存改动并拉取，分叉时需手动合并。"
if [[ -z "$changes" && "$(git rev-parse HEAD)" = "$up" ]]; then
  echo "已同步，无需推送。"
  exit 0
fi
git diff --cached --quiet || die "已有手动暂存的修改，请先完成或取消该次暂存。"
git --no-pager log --oneline "$up..HEAD"
# Preview in a temporary index. Cancelling leaves the real index unchanged.
tmp=$(mktemp -d) || die "无法创建临时索引。"
trap 'rm -f -- "$tmp/index" "$tmp/index.lock" "$tmp/paths" "$tmp/revs"; rmdir -- "$tmp" 2>/dev/null || true' EXIT
export GIT_INDEX_FILE=$tmp/index
git read-tree HEAD
git add -A -- .
tree=$(git write-tree)
git rev-list "$up..HEAD" > "$tmp/revs"
printf '%s\n' "$tree" >> "$tmp/revs"
# Check every pending commit including files removed in later commits.
while read -r rev; do
  git diff --name-only -z --diff-filter=ACMRT --no-renames "$up" "$rev" > "$tmp/paths"
  while IFS= read -r -d '' file; do
    if printf '%s\n' "$file" | grep -Eiq '(^|/)(\.env($|\.)|[^/]*\.env($|\.)|\.ssh|\.aws|\.npmrc|\.pypirc|\.netrc|id_(rsa|ed25519)|credentials?(\..*)?|secrets?(\..*)?|专利申请仓库|[^/]*passkey[^/]*|[^/]*\.(pem|p12|pfx|key|kdbx))(/|$)'; then die "已阻止可能的敏感文件 $file"; fi
    entry=$(git ls-tree "$rev" -- ":(literal)$file")
    [[ "$entry" != 160000* && "$entry" != 120000* ]] || die "已阻止嵌套仓库或链接 $file"
    [[ $(git cat-file -s "$rev:$file") -lt 104857600 ]] || die "大文件需单独处理 $file"
    rc=0
    git grep -IiqE '(github_pat_[a-zA-Z0-9_]{25,}|gh[pousr]_[A-Za-z0-9]{30,}|sk-[a-zA-Z0-9_-]{24,}|r8_[A-Za-z0-9]{25,}|AKIA[A-Z0-9]{16}|-----BEGIN [A-Z ]*PRIVATE KEY-----|https?://[^ /]+:[^ /]+@|([a-z_]*(api_?key|api_?token|password|access_token|client_secret))[[:space:]]*[:=][[:space:]]*["'\'']?[a-zA-Z0-9_./+-]{16,})' "$rev" -- ":(literal)$file" || rc=$?
    [[ $rc = 1 ]] || die "敏感信息检查未通过 $file"
  done < "$tmp/paths"
done < "$tmp/revs"
git -c core.quotepath=false --no-pager diff --stat "$up" "$tree"
unset GIT_INDEX_FILE
printf '\n即将把以上提交和未忽略的文件变更（包括删除）推送到 %s。\n确认无密钥、隐私或未授权素材后，输入 Y 并回车。直接回车取消。\n' "$repo"
read -r answer || exit 1
case "$answer" in y|Y|$'Y\r'|$'y\r') ;; *) echo '已取消。'; exit 0;; esac
[[ "$(git symbolic-ref --quiet --short HEAD)" = "$branch" && "$(git remote get-url --push --all origin)" = "$url" ]] || die "目标已变更。"
[[ "$(git rev-parse HEAD)" = "$base" ]] || die "HEAD changed, please try again."
git diff --cached --quiet || die "暂存区已变更。"
if [[ -n "$changes" ]]; then
  git add -A -- .
  [[ "$(git write-tree)" = "$tree" ]] || die "文件已变动，停止提交。请检查暂存区。"
  if ! git diff --cached --quiet; then git commit -m "Sync $(date '+%Y-%m-%d %H:%M:%S')"; fi
fi
[[ "$(git rev-parse 'HEAD^{tree}')" = "$tree" ]] || die "提交与预览不同，已停止。"
git push origin "HEAD:refs/heads/$branch" || die "推送未完成，本地提交已保留。"
echo "推送完成。"

