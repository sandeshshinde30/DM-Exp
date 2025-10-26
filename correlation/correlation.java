import java.io.*;
import java.util.*;

class Data {
    int index;
    List<Double> data;

    Data(int index, List<Double> data) {
        this.index = index;
        this.data = new ArrayList<>(data);
    }
}

public class correlation {

    List<Data> data = new ArrayList<>();
    Scanner sc = new Scanner(System.in);

    public void csvReader() {
        System.out.println("\n .................. Correlation .................. \n");

        String csvName = "stud_performance.csv";
        try (BufferedReader br = new BufferedReader(new FileReader(csvName))) {
            String headerLine = br.readLine();
            String headers[] = headerLine.split(",");

            System.out.println("\nAvailable columns:");
            for (int i = 0; i < headers.length; i++) {
                System.out.println((i + 1) + ". " + headers[i]);
            }

            System.out.print("\nEnter first column number: ");
            int col1 = sc.nextInt();
            System.out.print("Enter second column number: ");
            int col2 = sc.nextInt();

            List<Double> column1 = new ArrayList<>();
            List<Double> column2 = new ArrayList<>();

            String line;
            while ((line = br.readLine()) != null) {
                String values[] = line.split(",");
                column1.add(Double.parseDouble(values[col1 - 1]));
                column2.add(Double.parseDouble(values[col2 - 1]));
            }

            data.add(new Data(col1 - 1, column1));
            data.add(new Data(col2 - 1, column2));

            System.out.println("\nSelected Data:");
            System.out.println("Column " + col1 + ": " + column1);
            System.out.println("Column " + col2 + ": " + column2);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public double mean(List<Double> column) {
    double sum = 0;
        for (double val : column) {
            sum += val;
        }
        return sum / column.size();
    }

   void correlationMain() {
    List<Double> col1 = data.get(0).data;
    List<Double> col2 = data.get(1).data;

    double meanCol1 = mean(col1);
    double meanCol2 = mean(col2);

    System.out.println("\nMean of Column1: " + meanCol1);
    System.out.println("Mean of Column2: " + meanCol2);

    System.out.printf("\n%-6s %-6s %-6s %-6s %-8s %-8s %-10s %-10s\n",
                      "X", "Y", "X^", "Y^", "X-X^", "Y-Y^", "(X-X^)^2", "(Y-Y^)^2");

    double numerator = 0;
    double sumSqCol1 = 0;
    double sumSqCol2 = 0;

    

    for (int i = 0; i < col1.size(); i++) {
        double x = col1.get(i);
        double y = col2.get(i);

        double diffX = x - meanCol1;
        double diffY = y - meanCol2;

        numerator += diffX * diffY;
        sumSqCol1 += diffX * diffX;
        sumSqCol2 += diffY * diffY;

        double diffX2 = diffX * diffX;
        double diffY2 = diffY * diffY;

        System.out.printf("%-6.2f %-6.2f %-6.2f %-6.2f %-8.2f %-8.2f %-10.2f %-10.2f\n",
                          x, y, meanCol1, meanCol2, diffX, diffY, diffX2, diffY2);
    }

    System.out.println("\n\nSum( (x-x^) * (y-y^) ) : " + numerator);
    System.out.println("Sum((x-x^)^2) * sum((y-y^)^2) : " + sumSqCol1 * sumSqCol2);
    System.out.println();
    


    double denominator = Math.sqrt(sumSqCol1 * sumSqCol2);
    double correlation = numerator / denominator;


    System.out.println("Correlation coefficient : " + correlation);
    System.out.println();

    if (correlation > 0) {
        System.out.println("Type of correlation: Positive correlation");
    } else if (correlation < 0) {
        System.out.println("Type of correlation: Negative correlation");
    } else {
        System.out.println("Type of correlation: No correlation");
    }
}


    public static void main(String[] args) {
        correlation corr = new correlation();
        corr.csvReader();
        corr.correlationMain();

        System.out.println();
        System.out.println();



        // List<Double> col1 = corr.data.get(0).data;
        // List<Double> col2 = corr.data.get(1).data;

        // double meanCol1 = corr.mean(col1);
        // double meanCol2 = corr.mean(col2);

        // System.out.println("Mean of Column " + (corr.data.get(0).index + 1) + ": " + meanCol1);
        // System.out.println("Mean of Column " + (corr.data.get(1).index + 1) + ": " + meanCol2);
    }
}
