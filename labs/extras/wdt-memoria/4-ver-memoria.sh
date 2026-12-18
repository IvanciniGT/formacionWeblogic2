#!/bin/bash
# Memoria maxima con la que esta corriendo de verdad servidor1, preguntada a la propia JVM.
pid=$(/u01/jdk/bin/jps -v | grep 'weblogic.Name=servidor1' | cut -d' ' -f1)
/u01/jdk/bin/jcmd $pid VM.flags | tr ' ' '\n' | grep "^-XX:MaxHeapSize" | awk -F= '{printf "servidor1 (pid '$pid'): heap maximo %d MB\n", $2/1048576}'
