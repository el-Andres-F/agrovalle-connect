# Ejecutar en PowerShell, en la RAIZ de tu repo agrovalle-connect.
# 1) Copia esta carpeta "correcciones" encima del repo (misma estructura) ANTES de correr el script.
$ErrorActionPreference = "Stop"

# Validar localmente (Java 17). Si falla, NO sigas: avisame con el error.
.\mvnw.cmd -B clean verify

# Sacar node_modules del control de versiones y borrar archivos sobrantes
git rm -r --cached node_modules --ignore-unmatch
git rm --ignore-unmatch ci-github-actions.patch

git checkout -b feature/entrega-corte3
git add -A
git commit -m "feat: filtro por municipio, Flyway V1, ADR-004, README y limpieza para la entrega del Corte III"
git push -u origin feature/entrega-corte3
Write-Host "Ahora abre el Pull Request hacia main en GitHub y haz merge (dispara cd.yml)."
Write-Host "Cuando CI/CD esten en verde: git checkout main; git pull; git tag v3.0.0-final; git push origin v3.0.0-final"
