## IX35 Dash 0.1.1

- Mapa maior sem relógio duplicado (migração do layout original, preservando as outras peças).
- ix35 ligeiramente ampliada, atalhos mais legíveis e velocímetro digital simples.
- Luzes sazonais desligadas na atualização; aviso da tela inicial com a marca IX35 Dash.
- Rádio FM TopWay/NAVPRO experimental: seis memórias locais (toque para sintonizar; mantenha pressionado para salvar), sintonia em passos de 0,1 MHz e busca de emissoras quando o rádio toca. A seta ainda abre o rádio original.
- Mapa offline, botão Android Auto/ZLink e alternância da última fonte preservados.

O comando de frequência direta foi identificado no protocolo TopWay (referência: [TheCarLauncher, TwService](https://github.com/LazarC11/TheCarLauncher)). A confirmação da sintonia vem do MCU, não de dados simulados. Valide o rádio, Android Auto, câmera de ré e comandos de volante com o veículo estacionado antes de usar o launcher como tela inicial.

Fork independente de LiteDash, GPL-3.0; não substitui o firmware nem remove o launcher original. Atualizações assinadas mantêm o identificador do aplicativo e a chave existentes, e o Android poderá exigir confirmação para instalar.
