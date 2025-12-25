package dsaa.lab10;

import java.util.*;
//I used an adjacency matrix (int[][] arr) to represent the graph. Each document is assigned an index
// using a HashMap,and for each link, I set arr[i][j] = weight to mark a connection from document
// i to document j
public class Graph {
    int arr[][]; // Bağlantıları tutan adjancecy  matrisi
    HashMap<String,Integer> name2Int; // Belge adını matristeki indeksine eşleyen yapı
    @SuppressWarnings("unchecked")
    Entry<String, Document>[] arrDoc; //   Belgeleri indeks sırasıyla tutar (isim + belge)

    public Graph(SortedMap<String, Document> internet) {
        int size = internet.size(); //   Belge sayısını alır
        arr = new int[size][size]; //   adjancecy  matrisi oluşturur
        name2Int = new HashMap<>(); //   Belge adlarını indekslere eşleyecek map
        arrDoc = (Entry<String, Document>[]) new Entry[size]; //   Belgeleri saklamak için dizi

        int idx = 0;
        for (Entry<String, Document> e : internet.entrySet()) {
            name2Int.put(e.getKey(), idx); //   Belge adını indeksle eşleştir
            arrDoc[idx] = e;               //   Belgeyi diziye yerleştir
            idx++;                         //   Sonraki indeks
        }

        //   Bağlantılardan adjancecy  matrisini oluştur
        for (int i = 0; i < size; i++) {
            Document doc = arrDoc[i].getValue(); //   İlgili belgeyi al
            for (Link l : doc.link.values()) {   //   Belgedeki tüm bağlantıları dolaş
                Integer j = name2Int.get(l.ref); //   Hedef belgenin indeksini bul
                if (j != null) {
                    arr[i][j] = l.weight;        //   i'den j'ye bağlantıyı matrise yaz
                }
            }
        }
    }

    public String bfs(String start) {
        Integer s = name2Int.get(start); //   Başlangıç belgesinin indeksini al
        if (s == null) return null;      //   Belge yoksa null döndür

        int n = arr.length;
        boolean[] visited = new boolean[n]; //   Ziyaret edilen düğümleri takip et
        Queue<Integer> q = new LinkedList<>(); //   BFS için kuyruk
        List<String> result = new ArrayList<>(); //   Ziyaret sırasını saklar

        visited[s] = true;  //   Başlangıç düğümünü ziyaret edilmiş olarak işaretle
        q.offer(s);         //   Kuyruğa ekle

        //   BFS algoritması
        while (!q.isEmpty()) {
            int u = q.poll(); //   Kuyruktan bir düğüm al
            result.add(arrDoc[u].getKey()); //   Adını sonucu listeye ekle

            for (int v = 0; v < n; v++) {
                if (arr[u][v] > 0 && !visited[v]) { //   Bağlantı varsa ve ziyaret edilmediyse
                    visited[v] = true;  //   Ziyaret edildi olarak işaretle
                    q.offer(v);         //   Kuyruğa ekle
                }
            }
        }

        return String.join(", ", result); //   Adları virgülle birleştirip döndür
    }

    public String dfs(String start) {
        Integer s = name2Int.get(start); //   Başlangıç belgesinin indeksini al
        if (s == null) return null;      //   Yoksa null döndür

        int n = arr.length;
        boolean[] visited = new boolean[n]; //   Ziyaret takibi
        List<String> result = new ArrayList<>(); //   Ziyaret sırası

        dfsHelper(s, visited, result); //   Yardımcı fonksiyonla DFS başlat
        return String.join(", ", result); //   Sonucu virgülle birleştir
    }

    //   DFS için yardımcı (recursive) fonksiyon
    private void dfsHelper(int u, boolean[] visited, List<String> result) {
        visited[u] = true;                     //   Düğümü ziyaret edildi olarak işaretle
        result.add(arrDoc[u].getKey());        //   Adını ekle

        for (int v = 0; v < arr.length; v++) {
            if (arr[u][v] > 0 && !visited[v]) { //   Bağlantı varsa ve henüz ziyaret edilmemişse
                dfsHelper(v, visited, result);  //   Recursive çağrı
            }
        }
    }

    public int connectedComponents() {
        int n = arr.length;
        DisjointSetForest ds = new DisjointSetForest(n); //   Her düğüm için küme yapısı oluştur

        for (int i = 0; i < n; i++) {
            ds.makeSet(i); //   Her düğümü kendi kümesine koy
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (arr[i][j] > 0) {
                    ds.union(i, j); //   Bağlantı varsa kümeleri birleştir
                }
            }
        }

        return ds.countSets(); //   Bağımsız bağlantı bileşeni sayısını döndür
    }
}
