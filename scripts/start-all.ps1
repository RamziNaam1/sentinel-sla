# Script de lancement ordonné pour Windows (avec XAMPP MySQL déjà démarré)
# Prérequis :
#   1. XAMPP : MySQL démarré sur le port 3306 (root / mot de passe vide)
#   2. Docker Desktop : `docker compose up -d` (RabbitMQ + Mailpit)
#   3. Build effectué : `mvn clean package -DskipTests`

$ErrorActionPreference = "Stop"

$services = @(
    @{ Name = "config-server";        Port = 8888; Wait = 10 },
    @{ Name = "discovery-server";     Port = 8761; Wait = 12 },
    @{ Name = "api-gateway";          Port = 8080; Wait = 8  },
    @{ Name = "auth-service";         Port = 8081; Wait = 6  },
    @{ Name = "monitor-service";      Port = 8082; Wait = 6  },
    @{ Name = "incident-service";     Port = 8083; Wait = 6  },
    @{ Name = "notification-service"; Port = 8084; Wait = 6  },
    @{ Name = "demo-target-app";      Port = 8090; Wait = 4  }
)

foreach ($svc in $services) {
    $jar = Get-ChildItem -Path ".\$($svc.Name)\target" -Filter "$($svc.Name)-*.jar" |
           Where-Object { $_.Name -notmatch "sources|javadoc|original" } |
           Select-Object -First 1

    if (-not $jar) {
        Write-Error "JAR introuvable pour $($svc.Name). Exécute d'abord: mvn clean package -DskipTests"
    }

    Write-Host "Démarrage de $($svc.Name) (port $($svc.Port))..." -ForegroundColor Cyan
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "title $($svc.Name); java -jar `"$($jar.FullName)`""
    Start-Sleep -Seconds $svc.Wait
}

Write-Host "`nTous les services sont lancés !" -ForegroundColor Green
Write-Host "  Eureka Dashboard : http://localhost:8761"
Write-Host "  API Gateway      : http://localhost:8080"
Write-Host "  RabbitMQ UI      : http://localhost:15672 (guest / guest)"
Write-Host "  Mailpit Emails   : http://localhost:8025"
