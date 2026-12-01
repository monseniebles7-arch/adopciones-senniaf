@AGENTS.md

<!-- Las reglas del proyecto viven en AGENTS.md, que leen todas las herramientas de IA.
     Aquí va solo lo específico de Claude Code. No dupliques reglas en este archivo. -->

## Solo para Claude Code

- **Sin atribución:** nunca agregues `Co-Authored-By` en los commits ni "Generated with
  Claude Code" en los PR (`.claude/settings.json` lo desactiva).
- Al abrir sesión lee `PROGRESS.md` antes de tocar nada.
- Los valores reales de las variables de entorno están en `.idea/workspace.xml`
  (configuración "AdopcionesApplication (nube)"). Si los necesitas para probar, léelos de ahí
  sin imprimirlos en la terminal ni en el chat.
- En Windows, `curl` desde Git Bash daña las tildes si el JSON va en `-d "..."`: escribe el
  cuerpo en un archivo y usa `--data-binary @archivo` (así lo hace `scripts/demo/cargar-demo.sh`).
- Para pruebas contra la nube, arranca en otro puerto (`--server.port=8099`) y detén el
  proceso al terminar.
