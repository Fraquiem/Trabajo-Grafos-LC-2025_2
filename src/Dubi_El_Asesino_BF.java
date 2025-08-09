import java.util.*;

public class Dubi_El_Asesino_BF {
    private int cantAldeas;
    private List<Aldea> aldeasVecinas;

    public Dubi_El_Asesino_BF(int cantAldeas){
        this.cantAldeas = cantAldeas;
        aldeasVecinas = new ArrayList<>();
    }

    public void añadirVecino(Aldea aldea){
        aldeasVecinas.add(aldea);
    }

//    mas comentarios ;)

    // Clase interna para retornar resultados
    public static class ResultadoBF {
        public List<Integer> camino;
        public int victimas;

        public ResultadoBF(List<Integer> camino, int victimas) {
            this.camino = camino;
            this.victimas = victimas;
        }
    }

//    Estas dos clases son usadas para visualizar cosas con graphviz

    public void masVictimasCampanaman(int origen, List<Aldea> aldeas){
        ResultadoBF resultado = masVictimasCampanamanConResultado(origen, cantAldeas-1, aldeas);
        System.out.println("Camino mas corto de la aldea "+origen+": "+resultado.camino);
        System.out.println("Victimas totales: "+resultado.victimas);
    }


    //Esta clase si es la logica del algoritmo (Esta parte si la hice yo)
    public ResultadoBF masVictimasCampanamanConResultado(int origen, int destino, List<Aldea> aldeas){
        int[] caminoMasVictimas = new int[cantAldeas];      //Creo un arreglo para almacenar las victimas que voy recorriendo
        int[] victimas = new int[cantAldeas];               //este es el arreglo que almacena las victimas de cada aldea
        Arrays.fill(victimas, Integer.MIN_VALUE);           //[ayuda de gpt]: resulta que el valor maximo no funciona cuando queremos encontrar un maximo, entonces se
                                                            //toma como referencia el valor minimo de integer

        victimas[origen] = 0;   //Inicializo las victimas en el origne en 0 porque saliendo de su guarida no hay victimas
        caminoMasVictimas[origen] = -1;       //Y como en dijkstra, inicializo el origen en -1 para usarlo como referencia mas adelante

        for(int i=1; i<cantAldeas; i++){
            for(Aldea aldea: aldeasVecinas){
                if(victimas[aldea.origen] != Integer.MIN_VALUE && victimas[aldea.origen] + aldea.victimas > victimas[aldea.destino]){
//              Aqui recorro las aldeas y comparo las victimas de cada aldea con las de la aldea destino. LOgica parecida a dijsktra pero con > para el max
                    victimas[aldea.destino] = victimas[aldea.origen] + aldea.victimas;  //si es mayor y entra al id, lo almaceno como valor acumulativo de victimas
                    caminoMasVictimas[aldea.destino] = aldea.origen;    //lo mismo que en dijkstra, para almacenar el camino
                }
            }
        }

        //aca copie y pegue lo de dijkstra para imprimir el camino mas corto

        List<Integer> caminoMasCorto = new ArrayList<Integer>();  //uso arraylist porque itero mucho y me daba pereza implementar la logica de añadir chimbadas a un arreglo
        int aux = destino;
        while (aux!=-1){        //Un while que dura hasta llegar al origen (-1)
            caminoMasCorto.add(aux);    //añado el valor del destino al camino mas corto
            aux=caminoMasVictimas[aux];        //ahora el destino es el valor de la aldea anterior a el233
        }
//      aqui me di cuenta que me estaba retornando el camino bien pero al reves entonces solo lo volteo
        for(int i = 0; i < caminoMasCorto.size() / 2; i++){
            int temp = caminoMasCorto.get(i);
            caminoMasCorto.set(i, caminoMasCorto.get(caminoMasCorto.size() - 1 - i));
            caminoMasCorto.set(caminoMasCorto.size() - 1 - i, temp);
        }

        return new ResultadoBF(caminoMasCorto, victimas[destino]);
    }
}

