import java.io.*;
import java.util.*;

class Data{
    int index;
    List<Double> data;

    Data(int index,List<Double> data){
        this.index = index;
        this.data = new ArrayList<>(data);
    }
}

public class DBScan {
    List<Data> data = new ArrayList<>();
    double distMat[][];
    Scanner sc = new Scanner(System.in);
    String csvName;
    int noColumns = 0;
    List<Integer> selectedColumnNumbers;
    double eps;
    int minPts;
    boolean[] visited;
    int[] cluster;
    String[] pointType;



    public void csvReader(){
        System.out.println("\n .................. DBSCAN Algorithm .................. \n");
        csvName = "Mall_Customers.csv";

        try(BufferedReader br = new BufferedReader(new FileReader(csvName))){
            String headerLine = br.readLine();
            String headers[] = headerLine.split(",");
            System.out.println("\nAvailable columns : ");
            for(int i=0;i<headers.length;i++){
                System.out.println(i+1 + ". " + headers[i]);
            }

            System.out.print("\nNumber of columns to be selected : ");
            noColumns = sc.nextInt();

            selectedColumnNumbers = new ArrayList<>();

            for(int i=0;i<noColumns;i++){
                System.out.print("\nEnter " + (i+1)  + " column number : ");
                int selectedColumnNumber = sc.nextInt();
                selectedColumnNumbers.add(selectedColumnNumber);
            }

            String line;
            List<List<Double>> tmp = new ArrayList<>();
            for(int i=0;i<noColumns;i++) tmp.add(new ArrayList<>());

            while((line = br.readLine())!=null){
                String values[] = line.split(",");
                int index = 0;
                for(int cI : selectedColumnNumbers){
                    int columnIndex = cI-1;
                    double val = Double.parseDouble(values[columnIndex]);
                    tmp.get(index).add(val);
                    index++;
                }
            }

            int index = 0;
            for(int i=0;i<tmp.get(0).size();i++){
                List<Double> row = new ArrayList<>();
                for(int j=0;j<noColumns;j++){
                    row.add(tmp.get(j).get(i));
                }
                data.add(new Data(index,row));
                index++;
            }

            System.out.println("\n\nSelected Data : ");
            for(Data d : data){
                System.out.println(d.index + "  " + d.data);
            }

            int n = data.size();
            distMat = new double[n][n];

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public double ecludianDist(List<Double> a,List<Double> b){
        double sum = 0;
        for(int i=0;i<a.size();i++){
            sum += Math.pow(a.get(i)-b.get(i),2);
        }
        return Math.sqrt(sum);
    }

    public void calcDistMat(){
        int n = data.size();
        distMat = new double[n][n];
        for(int i=0;i<n;i++){
            for(int j=0;j<n;j++){
                if(i==j) distMat[i][j] = 0;
                else distMat[i][j] = ecludianDist(data.get(i).data, data.get(j).data);
            }
        }
    }

    public void printDistMat(double[][] distMat){
        int n = distMat.length;
        System.out.println("\nDistance Matrix : \n");
        System.out.print(String.format("%-12s", ""));

        for (int j = 0; j < n; j++) {
            System.out.print(String.format("%-12s", "P" + j));
        }

        System.out.println();

        for (int i = 0; i < n; i++) {
            System.out.print(String.format("%-12s", "P" + i));
            for (int j = 0; j < n; j++) {
                System.out.print(String.format("%-12.2f", distMat[i][j]));
            }
            System.out.println();
        }
    }

    public void getInitParameters(){
        System.out.print("\nEnter epsilon value : ");
        eps = sc.nextDouble();
        System.out.print("Enter minimum points : ");
        minPts = sc.nextInt();
    }

    public List<Integer> checkCloseNeighbours(int pointIndex){
    List<Integer> neighbors = new ArrayList<>();
    for(int i=0;i<data.size();i++){
        if(distMat[pointIndex][i] <= eps){
            neighbors.add(i);
        }
    }
    return neighbors;
}

public void expandCluster(int point, List<Integer> neighbors, int clusterId, int minPts){
    cluster[point] = clusterId;
    int i = 0;
    while(i < neighbors.size()){
        int n = neighbors.get(i);
        if(!visited[n]){
            visited[n] = true;
            List<Integer> nNeighbors = checkCloseNeighbours(n);
            if(nNeighbors.size() >= minPts){
                for(int x : nNeighbors){
                    if(!neighbors.contains(x)){
                        neighbors.add(x);
                    }
                }
            }
        }
        if(cluster[n] == 0){
            cluster[n] = clusterId;
        }
        if(cluster[n] != -1 && pointType[n].equals("")){
        pointType[n] = "Border";    
}


        i++;
    }
}

public void printClusters(){
    Map<Integer, List<Integer>> clusterMap = new HashMap<>();

    for(int i=0;i<cluster.length;i++){
        int c = cluster[i];
        if(!clusterMap.containsKey(c)){
            clusterMap.put(c, new ArrayList<>());
        }
        clusterMap.get(c).add(i);
    }

    System.out.println("\nClusters:");
    for(int key : clusterMap.keySet()){
        if(key == -1){
            System.out.println("Noise: " + clusterMap.get(key));
        } else {
            System.out.println("Cluster " + key + ": " + clusterMap.get(key));
        }
    }
}

public void printClusterDetails(){
    System.out.println("\nPoint details:");
    for(int i=0;i<data.size();i++){
        System.out.println("Point " + i + " -> Cluster " + cluster[i] + " -> " + pointType[i]);
    }
}


    
    public void DB_Scan(){
    int clusterId = 0;
    visited = new boolean[data.size()];
    cluster = new int[data.size()];
    pointType = new String[data.size()];
    Arrays.fill(pointType, "");

   
    for (int i = 0; i < data.size(); i++) {
        List<Integer> neighbors = checkCloseNeighbours(i);
        if (neighbors.size() >= minPts) {
            pointType[i] = "Core";
        }
    }


    for(int i = 0; i < data.size(); i++){
        if(visited[i]) continue;
        visited[i] = true;

        List<Integer> neighbors = checkCloseNeighbours(i);

        if(neighbors.size() < minPts){
            cluster[i] = -1;
            if (pointType[i].equals("")) pointType[i] = "Noise";
        } else {
            clusterId++;
            cluster[i] = clusterId;
            expandCluster(i, neighbors, clusterId, minPts);
        }
    }

 
    for(int i = 0; i < data.size(); i++){
        if(cluster[i] != -1 && pointType[i].equals("")){
            pointType[i] = "Border";
        }
    }
}


   

    public static void main(String[] args){
        DBScan d = new DBScan();
        d.csvReader();
        d.getInitParameters();
        d.calcDistMat();
        d.printDistMat(d.distMat);
        d.DB_Scan();
        d.printClusters();
        d.printClusterDetails();
    }
}
