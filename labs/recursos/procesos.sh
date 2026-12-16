#!/bin/bash
# Lista los procesos de esta máquina con su padre y su memoria.
# La imagen de Oracle no trae `ps` ni `top`: todo esto sale de /proc.
#
#   procesos.sh          una línea por proceso
#   procesos.sh -l       además, la línea de órdenes completa de los procesos Java
#
# La línea de órdenes se recorta a propósito: la del terminal web lleva la clave.
largo=no; [ "${1:-}" = "-l" ] && largo=si

printf '%6s %6s %7s  %s\n' PID PADRE MEMORIA QUÉ
for d in /proc/[0-9]*; do
    pid=${d#/proc/}
    [ -r "$d/cmdline" ] || continue
    orden=$(tr '\0' ' ' < "$d/cmdline" 2>/dev/null)
    [ -z "$orden" ] && continue
    padre=$(awk '/^PPid/ {print $2}' "$d/status" 2>/dev/null)
    mem=$(awk '/^VmRSS/ {printf "%d MB", $2/1024}' "$d/status" 2>/dev/null)

    case "$orden" in
        *weblogic.NodeManager*)  que="JAVA  Node Manager" ;;
        *weblogic.Name=*)        que="JAVA  servidor $(echo "$orden" | grep -o 'weblogic.Name=[^ ]*' | cut -d= -f2)" ;;
        *derby*)                 que="JAVA  Derby (base de datos de ejemplo)" ;;
        *ttyd*)                  que="ttyd  (el terminal web)" ;;
        *procesos.sh*)           continue ;;
        *"sort -n"*)             continue ;;   # el propio `sort` de este script
        *)                       que="${orden:0:90}" ;;
    esac
    printf '%6s %6s %7s  %s\n' "$pid" "$padre" "${mem:--}" "$que"

    if [ "$largo" = si ] && [ "$(cat "$d/comm" 2>/dev/null)" = java ]; then
        echo "$orden" | tr ' ' '\n' | grep -v -- '--add-' | sed 's/^/                        /'
    fi
done | sort -n
