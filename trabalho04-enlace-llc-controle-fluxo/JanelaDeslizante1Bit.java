/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 30/05/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: JanelaDeslizante1Bit.java
* Funcao...........: Classe que simula o comportamento de uma janela deslizante de 1 bit.
*************************************************************** */

public class JanelaDeslizante1Bit {
  private static int limiteEnvio = 0;
  private static int proximoNumeroDeSequencia = 0;
  private static int limiteReceber = 0;

  /* ***************************************************************
  * Metodo: podeEnviar
  * Funcao: Metodo que verifica se pode enviar um pacote
  * Parametros: void
  * Retorno: boolean
  *************************************************************** */
  public static boolean podeEnviar() {
    return proximoNumeroDeSequencia == limiteEnvio;
  } // fim do metodo podeEnviar

  /* ***************************************************************
  * Metodo: enviarPacote
  * Funcao: Metodo que envia um pacote
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public static void enviarPacote() {
    if (podeEnviar()) {
      proximoNumeroDeSequencia = (proximoNumeroDeSequencia + 1) % 2; // Alterna entre 0 e 1
    } else {
    } // fim do else
  } // fim do metodo enviarPacote

  /* ***************************************************************
  * Metodo: receberAck
  * Funcao: Metodo que recebe um ACK
  * Parametros: int ackNum
  * Retorno: boolean
  *************************************************************** */
  public static boolean receberAck(int ackNum) {
    if (ackNum == limiteEnvio) {
      limiteEnvio = (limiteEnvio + 1) % 2; // Alterna entre 0 e 1
      return true;
    } else {
    } // fim do else
    return false;
  } // fim do metodo receberAck

  /* ***************************************************************
  * Metodo: sequenciaEstaNaJanela
  * Funcao: Metodo que verifica se a sequencia esta na janela
  * Parametros: int seqNum
  * Retorno: boolean
  *************************************************************** */
  public static boolean sequenciaEstaNaJanela(int seqNum) {
    return seqNum == limiteReceber;
  } // fim do metodo sequenciaEstaNaJanela

  /* ***************************************************************
  * Metodo: receberPacote
  * Funcao: Metodo que recebe um pacote
  * Parametros: int seqNum
  * Retorno: void
  *************************************************************** */
  public static void receberPacote(int seqNum) {
    if (sequenciaEstaNaJanela(seqNum)) {
      limiteReceber = (limiteReceber + 1) % 2; // Alterna entre 0 e 1
    } else {
    } // fim do else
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
  public int getLimiteReceber() {
    return limiteReceber;
  } // fim do metodo getLimiteReceber

  /* ***************************************************************
  * Metodo: reset
  * Funcao: Metodo que reseta os valores da janela
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public static void reset() {
    limiteEnvio = 0;
    proximoNumeroDeSequencia = 0;
    limiteReceber = 0;
  } // fim do metodo reset

  /* ***************************************************************
  * Metodo: receberAckChecar
  * Funcao: Metodo que recebe um ACK para checar
  * Parametros: int seq
  * Retorno: boolean
  *************************************************************** */
  public static boolean receberAckChecar(int seq) {
    if (seq == limiteEnvio) {
      return true;
    } else {
    } // fim do else
    return false;
  } // fim do metodo receberAckChecar
} // fim da classe JanelaDeslizante1Bit
