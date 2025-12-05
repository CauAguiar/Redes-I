/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 30/05/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: JanelaDeslizanteGoBackN.java
* Funcao...........: Classe que simula o comportamento de uma janela deslizante Go-Back-N.
*************************************************************** */

public class JanelaDeslizanteGoBackN {
  static int limiteEnviar = 0;
  static int proximoNumeroDeSequencia = 0;
  private static int limiteReceber = 0;
  private static int tamanhoDaJanela = 4;
  static int contarAck = 0;
  static int timerRodando = 0;

  /* ***************************************************************
  * Metodo: comecarJanela
  * Funcao: Metodo que inicia a janela deslizante
  * Parametros: int tamanhoDaJanela
  * Retorno: void
  *************************************************************** */
  public static void comecarJanela(int tamanhoDaJanela) {
    JanelaDeslizanteGoBackN.tamanhoDaJanela = tamanhoDaJanela;
    reset();
  } // fim do metodo comecarJanela

  /* ***************************************************************
  * Metodo: podeEnviar
  * Funcao: Metodo que verifica se pode enviar um pacote
  * Parametros: void
  * Retorno: boolean
  *************************************************************** */
  public static boolean podeEnviar() {
    return proximoNumeroDeSequencia < limiteEnviar + tamanhoDaJanela
        && timerRodando != tamanhoDaJanela;
  } // fim do metodo podeEnviar

  /* ***************************************************************
  * Metodo: enviarPacote
  * Funcao: Metodo que envia um pacote
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public static synchronized void enviarPacote() {
    if (podeEnviar()) {
      proximoNumeroDeSequencia++;
    } else {
    } // fim do else
  } // fim do metodo enviarPacote

  /* ***************************************************************
  * Metodo: receberAck
  * Funcao: Metodo que recebe um ACK
  * Parametros: int ackNum
  * Retorno: boolean
  *************************************************************** */
  public static synchronized boolean receberAck(int ackNum) {
    if (ackNum == limiteEnviar) {
      limiteEnviar++;
      return true;
    } else {
    } // fim do else
    return false;
  } // fim do metodo receberAck

  /* ***************************************************************
  * Metodo: numeroDeSequenciaEstaNaJanela
  * Funcao: Metodo que verifica se o numero de sequencia esta na janela
  * Parametros: int seqNum
  * Retorno: boolean
  *************************************************************** */
  public static boolean numeroDeSequenciaEstaNaJanela(int seqNum) {
    return seqNum == limiteReceber;
  } // fim do metodo numeroDeSequenciaEstaNaJanela

  /* ***************************************************************
  * Metodo: receberAckCheck
  * Funcao: Metodo que recebe um ACK para checar o numero de sequencia
  * Parametros: int seq
  * Retorno: boolean
  *************************************************************** */
  public static boolean receberAckCheck(int seq) {
    if (seq == limiteEnviar) {
      contarAck++;
      return true;
    } else {
    } // fim do else
    return false;
  } // fim do metodo receberAckCheck

  /* ***************************************************************
  * Metodo: receberPacote
  * Funcao: Metodo que recebe um pacote
  * Parametros: int seqNum
  * Retorno: void
  *************************************************************** */
  public static synchronized void receberPacote(int seqNum) {
    limiteReceber = limiteReceber + 1;
  } // fim do metodo receberPacote

  /* ***************************************************************
  * Metodo: getProximoNumeroDeSequencia
  * Funcao: Metodo que retorna o proximo numero de sequencia
  * Parametros: void
  * Retorno: int
  *************************************************************** */
  public static int getProximoNumeroDeSequencia() {
    return proximoNumeroDeSequencia;
  } // fim do metodo getProximoNumeroDeSequencia

  /* ***************************************************************
  * Metodo: getLimiteReceber
  * Funcao: Metodo que retorna o limite de receber
  * Parametros: void
  * Retorno: int
  *************************************************************** */
  public static int getLimiteReceber() {
    return limiteReceber;
  } // fim do metodo getLimiteReceber

  /* ***************************************************************
  * Metodo: reset
  * Funcao: Metodo que reseta os valores da janela
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public static synchronized void reset() {
    limiteEnviar = 0;
    proximoNumeroDeSequencia = 0;
    limiteReceber = 0;
    contarAck = 0;
    timerRodando = 0;
  } // fim do metodo reset

  /* ***************************************************************
  * Metodo: getLimiteEnviar
  * Funcao: Metodo que retorna o limite de envio
  * Parametros: void
  * Retorno: int
  *************************************************************** */
  public static int getLimiteEnviar() {
    return limiteEnviar;
  } // fim do metodo getLimiteEnviar
} // fim da classe JanelaDeslizanteGoBackN
