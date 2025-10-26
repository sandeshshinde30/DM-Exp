import java.io.*;
import java.util.*;

class Data {
    int index;
    List<String> data;

    Data(int index, List<String> data) {
        this.index = index;
        this.data = new ArrayList<>(data);
    }
}

public class decisionTree {

    List<Data> data = new ArrayList<>();
    Scanner sc = new Scanner(System.in);
    String csvName;
    int noColumns = 0;
    List<Integer> selectedColumnNumbers;
    List<String> classLabels = new ArrayList<>();
    double parentEntropy = 0;
    String[] headers;

    public void csvReader() {
        System.out.println("\n .................. Decision Tree Algorithm .................. \n");

        try {

            
            csvName = "weather.csv";
            BufferedReader br = new BufferedReader(new FileReader(csvName));
            String headerLine = br.readLine();
            headers = headerLine.split(",");

            System.out.println("\nAvailable columns:");
            for (int i = 0; i < headers.length; i++) 
                System.out.println((i + 1) + ". " + headers[i]);

            System.out.print("\nEnter the class (target) column number: ");
            int classCol = sc.nextInt();

            System.out.print("Enter number of main columns to be selected: ");
            noColumns = sc.nextInt();

            selectedColumnNumbers = new ArrayList<>();
            for (int i = 0; i < noColumns; i++) {
                System.out.print("Enter column number " + (i + 1) + ": ");
                int col = sc.nextInt();
                if (col == classCol) {
                    System.out.println("You cannot select the class column again.");
                    i--;
                    continue;
                }
                selectedColumnNumbers.add(col);
            }

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(",");
                List<String> row = new ArrayList<>();
                for (int col : selectedColumnNumbers) 
                    row.add(values[col - 1]);
                classLabels.add(values[classCol - 1]);
                data.add(new Data(data.size(), row));
            }

            br.close();

            System.out.println("\n\nSelected Data:");
            for (int i = 0; i < data.size(); i++) 
                System.out.println(data.get(i).index + "  " + data.get(i).data + "  = Class: " + classLabels.get(i));

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    public Map<String, Map<String, Integer>> calcFreq(int attrColIndex) {
        Map<String, Map<String, Integer>> freqTable = new HashMap<>();

        for (int i = 0; i < data.size(); i++) {
            String attrValue = data.get(i).data.get(attrColIndex);
            String classValue = classLabels.get(i);

            freqTable.putIfAbsent(attrValue, new HashMap<>());
            Map<String, Integer> classMap = freqTable.get(attrValue);
            classMap.put(classValue, classMap.getOrDefault(classValue, 0) + 1);
        }

        return freqTable;
    }

    public void calcParentEntropy() {
        Map<String, Integer> freq = new HashMap<>();
        for (String label : classLabels) 
            freq.put(label, freq.getOrDefault(label, 0) + 1);

        System.out.println("\n\nClass counts:");
        for (String key : freq.keySet()) 
            System.out.println(key + " = " + freq.get(key));

        parentEntropy = entropyWithFreq(freq);
        System.out.println("\nParent Entropy : " + parentEntropy);
    }

    public double entropyWithFreq(Map<String, Integer> freqMap) {
        double total = 0;
        for (int count : freqMap.values()) total += count;

        double entropy = 0.0;
        for (int count : freqMap.values()) {
            if (count == 0) continue;
            double p = count / total;
            entropy -= p * (Math.log(p) / Math.log(2));
        }
        return entropy;
    }

    public double giniWithFreq(Map<String, Integer> freqMap) {
        double total = 0;
        for (int count : freqMap.values()) total += count;

        double gini = 1.0;
        for (int count : freqMap.values()) {
            double p = count / total;
            gini -= p * p;
        }
        return gini;
    }

    public void calculateGainAndGini() {
        int maxGainColIndex = 0;
        String maxGainAttribue = "";
        double maxGain = -1;

        int minGiniColIndex = 0;
        String minGiniAttribue = "";
        double minGini = Double.MAX_VALUE;

        System.out.println("\nCalculating Gain and Gini for attributes:\n");

        for (int i = 0; i < selectedColumnNumbers.size(); i++) {

            int colIndex = i;
            String columnName = headers[selectedColumnNumbers.get(i) - 1];

            System.out.println("\n Attribute : "+ columnName);
            System.out.println();

            Map<String, Map<String, Integer>> freqTable = calcFreq(colIndex);
            double totalRows = data.size();

            double weightedEntropy = 0.0;
            double weightedGini = 0.0;

            for (String attrVal : freqTable.keySet()) {
                Map<String, Integer> classCounts = freqTable.get(attrVal);

                double ent = entropyWithFreq(classCounts);
                double subtypeTotal = 0;
                for (int count : classCounts.values()) subtypeTotal += count;
                weightedEntropy += (subtypeTotal / totalRows) * ent;

                double gini = giniWithFreq(classCounts);
                weightedGini += (subtypeTotal / totalRows) * gini;

                System.out.println("Subtype '" + attrVal + "' counts: " + classCounts + 
                                   " , Entropy = " + ent + " , Gini = " + gini);
            }

            double gain = parentEntropy - weightedEntropy;
            System.out.println("\n Gain(" + columnName + ") = " + gain);
            System.out.println(" Weighted Gini(" + columnName + ") = " + weightedGini + "\n");

            if (gain > maxGain) { 
                maxGain = gain; 
                maxGainAttribue = columnName; 
                maxGainColIndex = colIndex; 
            }

            if (weightedGini < minGini) { 
                minGini = weightedGini; 
                minGiniAttribue = columnName; 
                minGiniColIndex = colIndex; 
            }

            System.out.println("---------------------------------------------------------\n");
        }

        System.out.println("Best attribute by Gain: " + maxGainAttribue + " (Gain = " + maxGain + ")");
        System.out.println("Best attribute by Gini: " + minGiniAttribue + " (Gini = " + minGini + ")");
    }

    public static void main(String[] args) {
        decisionTree dt = new decisionTree();
        dt.csvReader();
        dt.calcParentEntropy();
        dt.calculateGainAndGini();
    }
}
