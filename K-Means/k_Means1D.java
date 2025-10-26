import java.io.*;
import java.util.*;

class Data{
    int index;
    int data;

    Data(int index,int data){
        this.index = index;
        this.data = data;
    }
}

class Pair{
    int first;
    int second;

    Pair(int first,int second){
        this.first = first;
        this.second = second;
    }
}

public class k_Means1D {
    List<Data> data = new ArrayList<>();

    List<Pair> centeroids = new ArrayList<>();
     List<List<Integer>> dataInsideClusters = new ArrayList<>();
    // List<Integer> dist = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    String csvName;
    int clusters;
    boolean isStop = false;



    public void csvReader(){
        System.out.println("\n .................. K-Means Algorithm .................. \n");
        // System.out.print("\n Enter CSV file name : ");
        
        // csvName = sc.nextLine();
        csvName = "Mall_Customers.csv";

        
        try(BufferedReader br = new BufferedReader(new FileReader(csvName))){
            String headerLine = br.readLine();

            String headers[] = headerLine.split(",");
            System.out.println("\nAvailable columns : ");

           
            for(int i=0;i<headers.length;i++){
                System.out.println(i+1 + ". " + headers[i]);
            }

            System.out.print("\nSelected column number : ");
            int selectedColumnNumber = sc.nextInt();

            // if(selectedColumnNumber > headers.length())


            int columnIndex = selectedColumnNumber-1;

            String line;
            List<Integer> tmp = new ArrayList<>();

            while((line = br.readLine())!=null){
                String values[] = line.split(",");

                // System.out.println(values.length);

                tmp.add(Integer.parseInt(values[columnIndex]));
            }

            for(int i=0;i<tmp.size();i++){
                data.add(new Data(i, tmp.get(i)));
            }

            // System.err.println("Data : " + data);

            // for(Data d : data){
            //     System.out.println(d.index + "  " + d.data);
            // }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void selectClusters(){
        System.out.print("\nEnter number of cluesters  (2-"+  (data.size()-1) + ")  : ");
        clusters = sc.nextInt();
        // System.out.println("Clusters : "+clusters);
    }

    public void selectRandomCenteroids(){
        Random rand = new Random();

        Set<Integer> set =  new HashSet<>();

        while(set.size()<clusters){
            int randomIndex = rand.nextInt(data.size());

            if(!set.contains(data.get(randomIndex).data)){
                set.add(data.get(randomIndex).data);
                centeroids.add(new Pair(randomIndex, data.get(randomIndex).data));
            }
        }

        System.out.println("\nRandom selected centeroids : ");

        int cnt = 0;
        for(Pair centeroid : centeroids){
            System.out.println("centeroid (" + cnt + ") : " + centeroid.second);
            cnt++;
        }
        
        // while(!set.isEmpty()){
        //     centeroids.add(set.);
        // }
        // System.out.println(set);
    }

   

    // public List<Double> distance(int centeroid){
    //     List<Double> dist = new ArrayList<>();

    //     for(int num : data){
    //         if(num == centeroid) continue;
    //         dist.add(ecludianDistance(centeroid, num));    
    //     }

    //     return dist;
    // }

    public double  ecludianDistance(int a,int b){
        return (double) Math.sqrt((a-b)*(a-b));
    }

    public  List<List<Double>> computeDistance(){
        List<List<Double>> allDistances = new ArrayList<>();

        for(Pair centroid : centeroids){
            List<Double> dist = new ArrayList<>();

            for(Data d : data){
                dist.add(ecludianDistance(d.data,centroid.second));
            }

            allDistances.add(dist);
        }

        // System.out.println(allDistances);

        System.out.println("\n .......... Distance Matrix .......... \n");

        System.out.print("                   ");

        for(Data d : data){
            System.out.printf("%-10.1f", (double) d.data);
        }

         System.out.println("\n");

          int i = 0;
        for(Pair centeroid : centeroids){
           

            System.out.printf("Centeroid-%d (%d) : ", i,centeroid.second);
            
            for(double dist : allDistances.get(i)){
                 System.out.printf("%-10.1f", dist);
            }

            System.out.println("\n");

            i++;
        }

        return allDistances;
    }

    public void findClosetPoints() {
        List<List<Double>> allDistances = computeDistance(); 

 
        dataInsideClusters.clear();
        for (int i = 0; i < clusters; i++) {
            dataInsideClusters.add(new ArrayList<>());
        }

        for (Data d : data) {
            double minDist = Double.MAX_VALUE;
            int minCentroidIndex = -1;

  
        for (int i = 0; i < centeroids.size(); i++) {
            double dist = allDistances.get(i).get(d.index);  
            if (dist < minDist) {
                minDist = dist;
                minCentroidIndex = i;
            }
        }

        dataInsideClusters.get(minCentroidIndex).add(d.data);
    }


    System.out.println("Data points in each centroids cluster:");
    for (int i = 0; i < clusters; i++) {
        System.out.println("Centroid-" + i + " (" + centeroids.get(i).second + "): " + dataInsideClusters.get(i));
    }

    updateClusterCenteroids();
}


public void updateClusterCenteroids(){
    
    List<Pair> newCenteroids = new ArrayList<>();

    int i = 0;
    for(List<Integer> dataInCluster : dataInsideClusters){
        int sum = 0;
        
        for(int d : dataInCluster) sum += d;

        if(dataInCluster.size()==0) continue;

        newCenteroids.add(new Pair(i,sum/dataInCluster.size()));

        i++;
    }
    
    Set<Integer> set = new HashSet<>();

    System.out.println( "\n\nUpdated Centeroids : ");
    
        int cnt = 0;
        for(Pair centeroid : newCenteroids){
            System.out.println("centeroid (" + cnt + ") : " + centeroid.second);
            set.add(centeroid.second);
            cnt++;
        }

        boolean stop = true;
    // for(Pair centeroid : centeroids){
    //     if(!set.contains(centeroid.second)){
    //         stop = false;
    //         break;
    //     }
    // }

    for(int j=0;j<centeroids.size();j++){
        Pair oldCenteroid = centeroids.get(j);
        Pair newCenteroid = newCenteroids.get(j);

        if(oldCenteroid.second != newCenteroid.second){
            stop = false;
            break;
        }
    }

    centeroids = new ArrayList<>(newCenteroids);

    if(stop) isStop = true;
}

    public void k_means(){
       
        while(!isStop)  findClosetPoints();
        
    }


    public static void main(String[] args) {

        k_Means k = new k_Means();
        k.csvReader();

        k.selectClusters();

        k.selectRandomCenteroids();

        k.k_means();

        // // System.out.println(k.centeroids);

        // k.distanceCalculation();


        // System.out.println();
    }
}


