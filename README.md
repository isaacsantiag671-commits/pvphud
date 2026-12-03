# PvP HUD

HUD configurável para PvP (Fabric, client-side). Aperte **Right Shift** para abrir o painel.

## Recursos
- FPS, CPS (esquerdo | direito), ping, combo, coordenadas
- Armadura com durabilidade e teclas (WASD + mouse)
- **Holograma** animado do seu personagem
- **Tempo de jogo**: sessão atual e total acumulado por servidor
- Cor, escala e posição ajustáveis; config salva em `config/pvphud.json`
- Integração com o **Mod Menu**

Apenas informativo: nenhuma função dá vantagem injusta.

## Requisitos
Minecraft 1.21.1 · Fabric Loader 0.16+ · Fabric API · Java 21

## Build / publicação
```
gradle build                              # jar em build/libs/
MODRINTH_TOKEN=xxx gradle modrinth        # envia ao Modrinth
```
