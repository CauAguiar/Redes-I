/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 30/05/2024
* Ultima alteracao.: 19/06/2024
* Nome.............: JanelaDeslizanteRetransmissaoSeletiva.java
* Funcao...........: Classe que simula o comportamento de uma janela deslizante com retransmissao seletiva.
*************************************************************** */

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class JanelaDeslizanteRetransmissaoSeletiva {
  private static int limiteEnviar = 0;
  private static int proximoNumeroDeSequencia = 0;
  private static int tamanhoDaJanela = 4;
  static int contarAck = 0;
  static int timerRodando = 0;
  static TreeMap<Integer, EstadoDosPacotes> pacotesAck = new TreeMap<>();
  private static TreeMap<Integer, EstadoDosPacotes> limiteReceber = new TreeMap<>();
  static Set<Integer> nacksEnviados = new HashSet<>();

  /* ***************************************************************
  * Metodo: EstadoDosPacotes
  * Funcao: Enum que representa o estado dos pacotes
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  enum EstadoDosPacotes {
    ENVIADO, CONFIRMADO, NEGADO
  }

  /* ***************************************************************
  * Metodo: comecarJanela
  * Funcao: Metodo que inicia a janela deslizante
  * Parametros: int tamanhoDaJanela
  * Retorno: void
  *************************************************************** */
  public static void comecarJanela(int tamanhoDaJanela) {
    JanelaDeslizanteRetransmissaoSeletiva.tamanhoDaJanela = tamanhoDaJanela;
    reset();
  } // fim do metodo comecarJanela

  /* ***************************************************************
  * Metodo: podeEnviar
  * Funcao: Metodo que verifica se pode enviar um pacote
  * Parametros: void
  * Retorno: boolean
  *************************************************************** */
  public static boolean podeEnviar() {
    return getProximoNumeroDeSequencia() < limiteEnviar + tamanhoDaJanela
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
      int seqNumToSend = getProximoNumeroDeSequencia();
      if (nacksEnviados.contains(seqNumToSend)) {
        nacksEnviados.remove(seqNumToSend);
      } // fim do if
      pacotesAck.put(seqNumToSend, EstadoDosPacotes.ENVIADO);
      if (seqNumToSend == proximoNumeroDeSequencia) {
        proximoNumeroDeSequencia++;
      } // fim do if
    } else {
    } // fim do else
  } // fim do metodo enviarPacote

  /* ***************************************************************
  * Metodo: receberAck
  * Funcao: Metodo que recebe um ACK
  * Parametros: int ackNum
  * Retorno: void
  *************************************************************** */
  public static synchronized void receberAck(int ackNum) {
    if (pacotesAck.containsKey(ackNum) && pacotesAck.get(ackNum) == EstadoDosPacotes.ENVIADO) {
      pacotesAck.put(ackNum, EstadoDosPacotes.CONFIRMADO);
      if (nacksEnviados.contains(ackNum)) {
        nacksEnviados.remove(ackNum);
      } // fim do if
      limiteEnviar++;
    } else {
    } // fim do else
  } // fim do metodo receberAck

  /* ***************************************************************
  * Metodo: receberAckChecar
  * Funcao: Metodo que recebe um ACK para checar
  * Parametros: int seq
  * Retorno: boolean
  *************************************************************** */
  public static boolean receberAckChecar(int seq) {
    if (pacotesAck.containsKey(seq) && pacotesAck.get(seq) == EstadoDosPacotes.ENVIADO) {
      contarAck++;
      return true;
    } else {
    } // fim do else
    return false;
  } // fim do metodo receberAckChecar

  /* ***************************************************************
  * Metodo: receberNack
  * Funcao: Metodo que recebe um NACK
  * Parametros: int nackNum
  * Retorno: void
  *************************************************************** */
  public static synchronized void receberNack(int nackNum) {
    if (pacotesAck.containsKey(nackNum) && pacotesAck.get(nackNum) == EstadoDosPacotes.ENVIADO) {
      pacotesAck.put(nackNum, EstadoDosPacotes.NEGADO);
    } else {
    } // fim do else
  } // fim do metodo receberNack

  /* ***************************************************************
  * Metodo: numeroDeSequenciaEstaNaJanela
  * Funcao: Metodo que verifica se o numero de sequencia esta na janela
  * Parametros: int seqNum
  * Retorno: boolean
  *************************************************************** */
  public static boolean numeroDeSequenciaEstaNaJanela(int seqNum) {
    if (limiteReceber.containsKey(seqNum)) {
      // Verifica se o pacote com seqNum está marcado como ENVIADO
      return limiteReceber.get(seqNum) == EstadoDosPacotes.ENVIADO;
    } // fim do if
    return false;
  } // fim do metodo numeroDeSequenciaEstaNaJanela

  /* ***************************************************************
  * Metodo: receberPacote
  * Funcao: Metodo que recebe um pacote
  * Parametros: int seqNum
  * Retorno: void
  *************************************************************** */
  public static synchronized void receberPacote(int seqNum) {
    if (numeroDeSequenciaEstaNaJanela(seqNum)) {
      limiteReceber.put(seqNum, EstadoDosPacotes.CONFIRMADO);

      // Adiciona próximo número esperado à janela de recebimento
      limiteReceber.put(limiteReceber.isEmpty() ? 0 : limiteReceber.lastKey() + 1,
          EstadoDosPacotes.ENVIADO);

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
    for (Map.Entry<Integer, EstadoDosPacotes> entry : pacotesAck.entrySet()) {
      if (entry.getValue() == EstadoDosPacotes.NEGADO) {
        return entry.getKey();
      } // fim do if
    } // fim do for
    return proximoNumeroDeSequencia;
  } // fim do metodo getProximoNumeroDeSequencia

  /* ***************************************************************
  * Metodo: reset
  * Funcao: Metodo que reseta a janela
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public static synchronized void reset() {
    limiteEnviar = 0;
    proximoNumeroDeSequencia = 0;
    contarAck = 0;
    timerRodando = 0;
    pacotesAck.clear();
    limiteReceber.clear();

    for (int i = 0; i < tamanhoDaJanela; i++) {
      limiteReceber.put(i, EstadoDosPacotes.ENVIADO);
    } // fim do for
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
} // fim da classe JanelaDeslizanteRetransmissaoSeletiva
