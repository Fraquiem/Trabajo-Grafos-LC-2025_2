import java.util.*;

public class Dubi_El_Asesino_Dijkstra {
    private int cantAldeas;
    private List<List<Aldea>> aldeasVecinas;

    public Dubi_El_Asesino_Dijkstra(int cantAldeas){
        this.cantAldeas = cantAldeas;
        aldeasVecinas = new ArrayList<>();
        for(int i = 0; i < cantAldeas; i++){
            aldeasVecinas.add(new ArrayList<>());
        }
    }
    public void añadirVecino(Aldea aldea, int origen){
        aldeasVecinas.get(origen).add(aldea);
    }


    // Clase interna para retornar resultados
    public static class ResultadoDijkstra {
        public List<Integer> camino;
        public int distancia;
        public int victimas;

        public ResultadoDijkstra(List<Integer> camino, int distancia, int victimas) {
            this.camino = camino;
            this.distancia = distancia;
            this.victimas = victimas;
        }
    }
//    Estas dos clases son usadas para visualizar cosas con graphviz


    public void distanciaMasCortaPenestra(int origen){
        ResultadoDijkstra resultado = distanciaMasCortaPenestraConResultado(origen, cantAldeas-1);
        System.out.println("Camino mas corto de la aldea "+origen+": "+resultado.camino);
        if(resultado.distancia == Integer.MAX_VALUE){
            System.out.println("No hay camino desde la aldea "+origen+" hasta la aldea "+(cantAldeas-1));
        } else {
            System.out.println("Distancia total del camino mas corto: "+resultado.distancia);
        }
    }

    //Comentarios para entender que hijueputas estoy haciendo :)

//Esta clase si es la logica del algoritmo (Esta parte si la hice yo)
    public ResultadoDijkstra distanciaMasCortaPenestraConResultado(int origen, int destino){
        int[] pasos = new int[cantAldeas];  //Creo un arreglo donde voy a almacenar los pasos que voy a dar
        pasos[origen] = -1;     //El origen empieza en -1 para guia futura
        int[] distanciasMasCortas = new int[cantAldeas];     //Creo un arreglo de distancias mas cortas donde es inicializado con la cantidad de aldeas que doy
        Arrays.fill(distanciasMasCortas, Integer.MAX_VALUE); //Las inicializo en el maximo del integer para usarlo como referencia de si ya encontre la distancia minima
        distanciasMasCortas[origen] = 0;    //Dejo el inicio como 0 porque la distancia del origen al origen obviamente es nula

        PriorityQueue<int []> pq = new PriorityQueue<>(Comparator.comparingInt(arregloInt -> arregloInt[1]));
/*En esta parte, hago un pq donde cada elemento es [aldea, distancia]
el comparator se encarfa de tomar un arreglo de ints (arrelgoInt) e indicarle que tome la posicion 1, la cual seria la distancia.

(de gpt) la traduccion de la funcion lambda a codigo normal de comparators seria algo asi:

PriorityQueue<int[]> pq = new PriorityQueue<>(new Comparator<int[]>() {
    @Override····
    public int compare(int[] a, int[] b) {
        return Integer.compare(a[1], b[1]);
    }
3});
 */
        pq.add(new  int[]{origen, 0});      //Entonces aca añado a la pq un nuevo arreglo con nodo inicial = origen y distancia 0

        while (!pq.isEmpty()){      //while que asegura que salgan todos los elementos del pq
            int[] actual = pq.poll();   //Saca el valor actual (mas cercano) del pq para trabajar con el
            int origenTemp = actual[0];
            int distanciaTemp = actual[1];

            if(distanciaTemp > distanciasMasCortas[origenTemp]){
                continue;
            }
//Comparamos la distancia temporal con la aldea en el indice del origen temporal, si es mayor es porque ya encontro un camino mas corto
            for(Aldea aldeaIterante: aldeasVecinas.get(origenTemp)){    //Itera por las aldeas vecinas de la aldea en origenTemp, la que se itere sera el "destino"
                if(distanciasMasCortas[origenTemp] + aldeaIterante.distancia < distanciasMasCortas[aldeaIterante.destino]) {
//Logica del if: distanciaActualDelOrigen + distanciaDelDestino < distanciaMasCortaDelDestino | Si lo cumple, entra al if porque encontro un camino mas corto
                    distanciasMasCortas[aldeaIterante.destino] = distanciasMasCortas[origenTemp] + aldeaIterante.distancia; //Pone el nuevo camino mas corto
                    pasos[aldeaIterante.destino] = origenTemp;      //Grabamos el paso dado cuando se encontro el camino mas corto
                    pq.add(new int[]{aldeaIterante.destino, distanciasMasCortas[aldeaIterante.destino]});  //ahora agrega el nuevo camino y su aldea al pq para trabajarlo
                }
            }   //muere el for


        }   //muere el while

/*Los pasos grabados no van a retornar el camino (casi q no soluciono esto)
la logica que tienen los hijueputas pasos es que la posicion i de un arreglo tendra un valor el cual sera la aldea desde la que se llego, entonces si yo quiero saber
como llegar a la aldea 2, tengo que mirar el valor que haya en la posicion 2 del arreglo pasos y asi sucesivamente hasta llegar a -1 (origen)

Como en los ejemplos de salida del archivo el final siempre era 6, asumi que el destino siempre iba a ser el ultimo nodo, por lo que lo tome mas abajo en el valor del
destino, puesto que me tengo que ir devolviendo en pasos hasta llegar al origen
 */

        List<Integer> caminoMasCorto = new ArrayList<Integer>();  //uso arraylist porque itero mucho y me daba pereza implementar la logica de añadir chimbadas a un arreglo
        int aux = destino;     //destino
        while (aux!=-1){        //Un while que dura hasta llegar al origen (-1)
            caminoMasCorto.add(aux);    //añado el valor del destino al camino mas corto
            aux=pasos[aux];        //ahora el destino es el valor de la aldea anterior a el23
        }
//      aqui me di cuenta que me estaba retornando el camino bien pero al reves entonces solo lo volteo
        for(int i = 0; i < caminoMasCorto.size() / 2; i++){
            int temp = caminoMasCorto.get(i);
            caminoMasCorto.set(i, caminoMasCorto.get(caminoMasCorto.size() - 1 - i));
            caminoMasCorto.set(caminoMasCorto.size() - 1 - i, temp);
        }
        // Calcular víctimas totales del camino - SOLO las aristas del camino
        int victimasTotal = 0;
        for (int i = 0; i < caminoMasCorto.size() - 1; i++) {
            int nodoOrigen = caminoMasCorto.get(i);
            int nodoDestino = caminoMasCorto.get(i + 1);

            // Buscar la arista específica del camino
            for (Aldea aldea : aldeasVecinas.get(nodoOrigen)) {
                if (aldea.destino == nodoDestino) {
                    victimasTotal += aldea.victimas;
                    break;
                }
            }
        }

        return new ResultadoDijkstra(caminoMasCorto, distanciasMasCortas[destino], victimasTotal);
    }
}