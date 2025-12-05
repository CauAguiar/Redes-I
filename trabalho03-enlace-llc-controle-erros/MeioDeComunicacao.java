/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 25/05/2024
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Classe que simula o meio de comunicacao entre o transmissor e o receptor.
*************************************************************** */

import java.util.concurrent.Semaphore;

public class MeioDeComunicacao extends Thread {
  private CamadaFisicaReceptora cfr;
  static int fluxoBrutoDeBitsPontoB[];
  static int fluxoBrutoDeBitsPontoA[];
  static Semaphore semaforoTransmissao;
  static int tipoDeDeteccaoDeErro;
  static double probabilidade;

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread do meio de comunicacao
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    // Inicializa o vetor de bits do ponto B com o mesmo tamanho do ponto A
    fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBitsPontoA.length];

    semaforoTransmissao = new Semaphore(0);
    // Inicia a animacao do fluxo de bits do ponto A para o B
    AnimacaoFluxoDeBits.iniciarAnimacao(fluxoBrutoDeBitsPontoA);

    // Adquire o semaforo, e quando liberado, o fluxo de bits do ponto A
    // eh para ser igual ao do ponto B
    try {
      semaforoTransmissao.acquire();
    } catch (InterruptedException e) {
      e.printStackTrace();
    } // fim do try/catch

    // Coloquei para ocorrer o erro ja durante a animacao visual na classe AnimacaoFluxoDeBits!!!!!!!!!!!!!!!!!!!!!!!!!!!!!

    // Instancia a camada fisica receptora e passa o fluxo B pelo metodo
    cfr = new CamadaFisicaReceptora();
    cfr.camadaFisicaReceptora(fluxoBrutoDeBitsPontoB);
  } // fim do metodo run

  /* ***************************************************************
  * Metodo: meioDeComunicacao
  * Funcao: Metodo que recebe o fluxo de bits do transmissor e inicia a thread do meio de comunicacao
  * Parametros: int[] fluxoBrutoDeBits
  * Retorno: void
  *************************************************************** */
  public void meioDeComunicacao(int[] fluxoBrutoDeBits) {
    fluxoBrutoDeBitsPontoA = fluxoBrutoDeBits;
    start();
  } // fim do metodo meioDeComunicacao
} // fim da classe MeioDeComunicacao
