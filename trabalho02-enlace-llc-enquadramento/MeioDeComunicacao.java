/* ***************************************************************
* Autor............: Caue Rodrigues de Aguiar
* Matricula........: 202210181
* Inicio...........: 13/03/2024
* Ultima alteracao.: 05/05/2024
* Nome.............: MeioDeComunicacao.java
* Funcao...........: Classe que simula o meio de comunicacao entre o transmissor e o receptor.
*************************************************************** */

import java.util.Arrays;
import java.util.concurrent.Semaphore;

public class MeioDeComunicacao extends Thread {
  private CamadaFisicaReceptora cfr;
  static int fluxoBrutoDeBitsPontoB[];
  static int fluxoBrutoDeBitsPontoA[];
  static Semaphore semaforoTransmissao = new Semaphore(0);

  /* ***************************************************************
  * Metodo: run
  * Funcao: Metodo que inicia a thread do meio de comunicacao
  * Parametros: void
  * Retorno: void
  *************************************************************** */
  public void run() {
    // Inicializa o vetor de bits do ponto B com o mesmo tamanho do ponto A
    fluxoBrutoDeBitsPontoB = new int[fluxoBrutoDeBitsPontoA.length];

    // Inicia a animacao do fluxo de bits do ponto A para o B
    AnimacaoFluxoDeBits.iniciarAnimacao(fluxoBrutoDeBitsPontoA);

    // Adquire o semaforo, e quando liberado, o fluxo de bits do ponto A
    // eh para ser igual ao do ponto B
    try {
      semaforoTransmissao.acquire();
    } catch (InterruptedException e) {
      e.printStackTrace();
    } // fim do try/catch

    // Se o fluxo for diferente um do outro, eh porque houve erro na transmissao
    while (!Arrays.equals(fluxoBrutoDeBitsPontoA, fluxoBrutoDeBitsPontoB)) {
      for (int i = 0; i < fluxoBrutoDeBitsPontoB.length; i++) {
        System.err.println("Erro na transmissao");
        System.out.println("start");
        for (int j = 0; j < fluxoBrutoDeBitsPontoB.length; j++) {
          System.out.println(ManipularBits.mostrarBits(fluxoBrutoDeBitsPontoA[j]) + " " + ManipularBits.mostrarBits(fluxoBrutoDeBitsPontoB[j]));
        } // fim do for
        System.out.println("end");
      } // fim do for
      try {
        Thread.sleep(1000);
      } catch (InterruptedException e) {
        e.printStackTrace();
      } // fim do try/catch
    } // fim do while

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
