## IX35 Dash 0.1.2

- Faróis principais e de neblina da imagem original da ix35 acendem juntos em LED branco conforme o sinal nativo de iluminação. Sem sinal confirmado, ficam apagados. A integração deve ser validada na NAVPRO.
- Busca FM com frequência estável e mensagem "Buscando emissora…" até o sintonizador confirmar o fim da busca, com alternativa por intervalo sem mudanças para firmwares que não enviam o estado da busca.
- Controles de sintonia −/+ (0,1 MHz) ao lado da frequência; busca automática, play/pausa e seis memórias preservados. Durante a busca, aguarde seu término para sintonizar ou gravar memórias.
- Relógio duplicado do cabeçalho IX35 removido; permanecem o relógio nativo, saudação, data e indicadores existentes.
- Preservados mapa offline, Android Auto/ZLink, última fonte de mídia, layout, configurações e assinatura.

Teste os faróis, rádio, Android Auto, comandos de volante e câmera de ré com o veículo estacionado. A identificação do estado dos faróis e o fim da busca dependem dos eventos enviados pelo MCU da central. Referência do protocolo de rádio: [TheCarLauncher](https://github.com/LazarC11/TheCarLauncher). Fork independente de LiteDash, GPL-3.0; não altera o firmware.

Atualize pelo próprio aplicativo; o Android pode pedir confirmação para instalar. Não é necessário desinstalar a versão anterior.
