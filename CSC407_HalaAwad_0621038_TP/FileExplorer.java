// Import necessary Java libraries for GUI components and file operations
import javax.swing.*;
import javax.swing.filechooser.FileSystemView;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.ArrayList;
import java.util.Stack;
import java.util.Comparator;

// Main GUI class
public class FileExplorer extends JFrame {
    // GUI components and variables
    private JList<File> fileList;                          // File list display
    private DefaultListModel<File> listModel;              // Data model for the file list
    private JTextArea filePreview;                         // Preview panel for text files
    private File currentDirectory;                         // Current folder being explored
    private Stack<File> historyStack = new Stack<>();      // Stack to store folder history for back navigation

    // Search and filter components
    private JTextField searchField;
    private JTextField extFilterField;
    private JTextField sizeFilterField;
    private JCheckBox sizeGreaterCheckbox;
    private JComboBox<String> sortComboBox;
    private JLabel currentPathLabel;

 // Constructor to initialize the application window and GUI components
    public FileExplorer() {
        // Set the title that appears on the window frame
        setTitle("Java OS File Explorer");

        // Set the width and height of the window (1000x600 pixels)
        setSize(1000, 600);

        // Close the application when the window is closed
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Center the window on the screen when it launches
        setLocationRelativeTo(null);

        // Set the current directory to the user's default home folder (e.g., Desktop)
        currentDirectory = FileSystemView.getFileSystemView().getHomeDirectory();

        // Create a model that will hold the list of files and folders
        listModel = new DefaultListModel<>();

        // Create a JList to display file/folder objects using the model above
        fileList = new JList<>(listModel);

        // Add scroll functionality to the file list (in case many files are displayed)
        JScrollPane listScrollPane = new JScrollPane(fileList);

        // Create a text area to show the contents of .txt files
        filePreview = new JTextArea();

        // Make the preview read-only (no editing)
        filePreview.setEditable(false);

        // Add scroll support to the preview area
        JScrollPane previewScrollPane = new JScrollPane(filePreview);

        // SPLIT PANE: LEFT = file list | RIGHT = preview panel

        // Create a horizontal split pane that separates the file list and preview area
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScrollPane, previewScrollPane);

        // Set the initial divider position so that the left pane takes 500px width
        splitPane.setDividerLocation(500);

        // Add the split pane to the center of the window layout
        add(splitPane, BorderLayout.CENTER);

     // Top Panel: Contains navigation controls (Back + Path) and search/filter inputs
     // Create a top-level panel using BorderLayout to separate nav and filters vertically
     JPanel topPanel = new JPanel(new BorderLayout());

     // Navigation Panel (top row with Back button and current path)
     JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Align components to the left

     // Create a Back button to navigate to the previous directory
     JButton backButton = new JButton("⬅ Back");

     // Label to show the currently viewed directory path
     currentPathLabel = new JLabel("Path: " + currentDirectory.getAbsolutePath());

     // Add the Back button and path label to the nav panel
     navPanel.add(backButton);
     navPanel.add(currentPathLabel);

     // Add nav panel to the top area of the topPanel
     topPanel.add(navPanel, BorderLayout.NORTH);

     // Search & Filter Panel (below the nav panel)
     JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Align components to the left

     // Search field for matching file/folder names
     searchField = new JTextField(15); // Input box for search keyword

     // Extension filter (e.g., "txt", "jpg")
     extFilterField = new JTextField(5); // Input box for filtering by extension

     // Size filter input (in kilobytes)
     sizeFilterField = new JTextField(5); // Input box for file size value

     // Checkbox to choose between "greater than" or "less than" logic for size filter
     sizeGreaterCheckbox = new JCheckBox(">"); // Checked = size >, Unchecked = size <

     // Dropdown to let user sort files by size
     sortComboBox = new JComboBox<>(new String[]{
         "None",               // No sorting
         "Size Ascending",     // Smallest to largest
         "Size Descending"     // Largest to smallest
     });

     // Button to trigger filtering based on current inputs
     JButton filterButton = new JButton("Apply Filters");

     // === Add all filter components to the search panel in order ===
     searchPanel.add(new JLabel("Search:"));         // Label for name search
     searchPanel.add(searchField);                   // Text field for name search

     searchPanel.add(new JLabel("Ext:"));            // Label for extension
     searchPanel.add(extFilterField);                // Extension input

     searchPanel.add(new JLabel("Size (KB):"));      // Label for size filter
     searchPanel.add(sizeGreaterCheckbox);           // Size filter operator (>)
     searchPanel.add(sizeFilterField);               // Size input

     searchPanel.add(new JLabel("Sort:"));           // Label for sort dropdown
     searchPanel.add(sortComboBox);                  // Sorting dropdown

     searchPanel.add(filterButton);                  // Filter button

     // Add the search panel to the bottom of the topPanel
     topPanel.add(searchPanel, BorderLayout.SOUTH);

     // Add the entire topPanel (nav + filter) to the top area of the window
     add(topPanel, BorderLayout.NORTH);

  // Bottom Panel: Operation Buttons (Open, Create, Delete, Rename, Copy, Move)
  // Create a panel to hold the file operation buttons
  JPanel buttonPanel = new JPanel(); // Default layout is FlowLayout (centered)

  // Create individual buttons for different file actions
  // Opens the selected file or folder
  JButton openButton = new JButton("Open");

  // Creates a new file in the current directory
  JButton createButton = new JButton("Create File");

  // Deletes the selected file or folder
  JButton deleteButton = new JButton("Delete");

  // Renames the selected file or folder
  JButton renameButton = new JButton("Rename");

  // Copies the selected file/folder to another location
  JButton copyButton = new JButton("Copy To...");

  // Moves the selected file/folder to another location
  JButton moveButton = new JButton("Move To...");

  // Add all buttons to the button panel (left to right) 
  buttonPanel.add(openButton);
  buttonPanel.add(createButton);
  buttonPanel.add(deleteButton);
  buttonPanel.add(renameButton);
  buttonPanel.add(copyButton);
  buttonPanel.add(moveButton);

  // Add the complete button panel to the bottom (SOUTH) of the main window
  add(buttonPanel, BorderLayout.SOUTH);


        // Load initial files in home directory
        loadFiles(currentDirectory);

     // Set up the "Back" button to navigate to the previous directory
        backButton.addActionListener(e -> {
            // Check if there's a previous directory stored in the history stack
            if (!historyStack.isEmpty()) {
                // Pop the last visited directory from the stack
                // This gives us the previous location before the last folder change
                currentDirectory = historyStack.pop();

                // Load the contents of that previous directory into the file list
                loadFiles(currentDirectory);
            }
            // If the history stack is empty, do nothing 
        });


     // Add a mouse listener to detect user clicks on items in the file list
        fileList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                // Get the selected file or folder from the list
                File selected = fileList.getSelectedValue();

                // If nothing is selected, do nothing
                if (selected == null) return;

                // Check if it was a double-click
                if (e.getClickCount() == 2) {
                    // If the selected item is a directory (folder)
                    if (selected.isDirectory()) {
                        // Save the current directory to the history stack for "Back" functionality
                        historyStack.push(currentDirectory);

                        // Change the current directory to the one double-clicked
                        currentDirectory = selected;

                        // Load the contents of the new directory into the file list
                        loadFiles(currentDirectory);
                    } else {
                        // If it's a file (not a folder), try to open or preview it
                        openFile(selected);
                    }
                }
            }
        });


     // Set up the "Open" button to perform the same action as a double-click on a list item
        openButton.addActionListener(e -> {
            // Get the currently selected file or folder from the list
            File selected = fileList.getSelectedValue();

            // If an item is selected, proceed
            if (selected != null) {
                // If the selected item is a directory (i.e., folder)
                if (selected.isDirectory()) {
                    // Save the current directory path in the history stack
                    // This allows the "Back" button to return to it
                    historyStack.push(currentDirectory);

                    // Update the current directory to the selected folder
                    currentDirectory = selected;

                    // Reload the file list with the contents of the new directory
                    loadFiles(currentDirectory);
                } else {
                    // If the selected item is a file, open it
                    // Text files will be previewed in the panel; others will open externally
                    openFile(selected);
                }
            }
        });


     // Set up the "Create File" button functionality
        createButton.addActionListener(e -> {
            // Prompt the user to enter a file name using an input dialog
            String name = JOptionPane.showInputDialog("Enter file name:");

            // Proceed only if the user entered a name and didn't cancel or leave it empty
            if (name != null && !name.isEmpty()) {
                try {
                    // Create a File object representing the new file in the current directory
                    File newFile = new File(currentDirectory, name);

                    // Attempt to create the actual file on the disk
                    if (newFile.createNewFile()) {
                        // If creation is successful, reload the file list to show the new file
                        loadFiles(currentDirectory);
                    } else {
                        // If the file already exists, show an error message
                        JOptionPane.showMessageDialog(this, "File already exists.");
                    }
                } catch (IOException ex) {
                    // Handle any input/output error during file creation
                    JOptionPane.showMessageDialog(this, "Error creating file.");
                }
            }
        });


     // Set up the "Delete" button to remove the selected file or folder
        deleteButton.addActionListener(e -> {
            // Get the currently selected item in the file list
            File selected = fileList.getSelectedValue();

            // If a file/folder is selected and deletion is successful
            if (selected != null && selected.delete()) {
                // Reload the file list to reflect the deletion
                loadFiles(currentDirectory);
            } else {
                // If nothing is selected or deletion fails (e.g., file is open, permission denied)
                JOptionPane.showMessageDialog(this, "Failed to delete file/folder.");
            }
        });


     // Set up the "Rename" button to rename a selected file or folder
        renameButton.addActionListener(e -> {
            // Get the currently selected item (file or folder) from the file list
            File selected = fileList.getSelectedValue();

            // Proceed only if something is selected
            if (selected != null) {
                // Show an input dialog asking for the new name
                // Pre-fill it with the current name of the selected item
                String newName = JOptionPane.showInputDialog("Enter new name:", selected.getName());

                // Continue only if the user entered a valid name (not null or empty)
                if (newName != null && !newName.isEmpty()) {
                    // Create a new File object with the new name in the same parent directory
                    File renamed = new File(selected.getParentFile(), newName);

                    // Attempt to rename the file or folder
                    if (selected.renameTo(renamed)) {
                        // If successful, refresh the file list to show updated name
                        loadFiles(currentDirectory);
                    } else {
                        // If rename fails (e.g., file in use or name conflict), show error
                        JOptionPane.showMessageDialog(this, "Rename failed.");
                    }
                }
            }
        });


        // Copy or move files
        copyButton.addActionListener(e -> copyOrMoveFile(false));
        moveButton.addActionListener(e -> copyOrMoveFile(true));
        filterButton.addActionListener(e -> applySearchAndFilter());
    }


    // Load files from the current directory into the list model
    private void loadFiles(File directory) {
        listModel.clear(); // clear old entries
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                listModel.addElement(file); // add each file to the list
            }
        }
        // Update path label and clear preview
        currentPathLabel.setText("Path: " + directory.getAbsolutePath());
        filePreview.setText("");
    }

 // Open a selected file: preview .txt files in the app, open others using system default app
    private void openFile(File file) {
        try {
            // Check if the file is a text file (based on extension)
            if (file.getName().toLowerCase().endsWith(".txt")) {
                // Read the content of the text file as a string
                String content = Files.readString(file.toPath());

                // Display the file content in the right-hand preview pane
                filePreview.setText(content);
            } else {
                // If it's not a .txt file, inform the user that the file will be opened externally
                filePreview.setText("Opening externally...");

                // Use the desktop's default application to open the file (e.g., PDF viewer, image viewer, etc.)
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            // If an error occurs (e.g., file can't be read or opened), show an error message in the preview panel
            filePreview.setText("Error opening file.");
        }
    }


 // Apply multiple filters and sorting options to the file list
    private void applySearchAndFilter() {
        // Get the text from the search and filter input fields
        String searchTerm = searchField.getText().trim().toLowerCase();      // Search by file name
        String extFilter = extFilterField.getText().trim().toLowerCase();    // Filter by extension
        String sizeText = sizeFilterField.getText().trim();                  // Size filter input
        boolean isGreater = sizeGreaterCheckbox.isSelected();                // True = filter by size > X

        // Clear the existing file list before showing filtered results
        listModel.clear();

        // Get all files/folders in the current directory
        File[] files = currentDirectory.listFiles();

        // Create a list to store files that pass all filter checks
        List<File> filteredFiles = new ArrayList<>();

        // If files are not null, start filtering
        if (files != null) {
            for (File file : files) {
                boolean matches = true; // assume match, unless a filter fails

                // Filter by file name (search term) 
                if (!searchTerm.isEmpty() && !file.getName().toLowerCase().contains(searchTerm)) {
                    matches = false;
                }

                // Filter by file extension (e.g., .txt, .jpg) 
                if (!extFilter.isEmpty() && !file.getName().toLowerCase().endsWith(extFilter)) {
                    matches = false;
                }

                // Filter by file size (in kilobytes) 
                if (!sizeText.isEmpty()) {
                    try {
                        long sizeKB = file.length() / 1024;          // Convert file size to KB
                        long filterSize = Long.parseLong(sizeText);  // Convert user input to number

                        // Apply size filter: greater than or less than based on checkbox
                        if (isGreater && sizeKB <= filterSize) {
                            matches = false;
                        } else if (!isGreater && sizeKB >= filterSize) {
                            matches = false;
                        }
                    } catch (NumberFormatException ex) {
                        // If user typed a non-number in the size box, show error and stop
                        JOptionPane.showMessageDialog(this, "Invalid size input.");
                        return;
                    }
                }

                // If all filters passed, add the file to the results list
                if (matches) {
                    filteredFiles.add(file);
                }
            }
        }
       

        // Apply sorting option if selected 
        String sortOption = (String) sortComboBox.getSelectedItem();

        if (sortOption != null && !sortOption.equals("None")) {
            Comparator<File> sizeComparator = Comparator.comparingLong(File::length);

            // Reverse for descending
            if (sortOption.equals("Size Descending")) {
                sizeComparator = sizeComparator.reversed();
            }

            // Sort the filtered list
            filteredFiles.sort(sizeComparator);
        }

        // Display the filtered and sorted files in the list view 
        for (File file : filteredFiles) {
            listModel.addElement(file);
        }
    }



 // Core method to handle both "Copy To..." and "Move To..." actions
 private void copyOrMoveFile(boolean move) {
     // Get the currently selected file or folder from the list
     File selected = fileList.getSelectedValue();
     if (selected == null) return; // Exit if nothing is selected

     // Set up a file chooser to let user select destination directory
     JFileChooser chooser = new JFileChooser();
     chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY); // Only allow folders
     chooser.setDialogTitle(move ? "Move To..." : "Copy To...");   // Change dialog title accordingly
     int option = chooser.showDialog(this, "Select");

     // If user confirms the folder selection
     if (option == JFileChooser.APPROVE_OPTION) {
         File destDir = chooser.getSelectedFile(); // Get selected directory

         // Ask the user if they want to create a new subfolder at the destination
         int createOption = JOptionPane.showConfirmDialog(
             this,
             "Do you want to create a new folder in this location?",
             "Create New Folder",
             JOptionPane.YES_NO_OPTION
         );

         // If yes, prompt for folder name
         if (createOption == JOptionPane.YES_OPTION) {
             String folderName = JOptionPane.showInputDialog("Enter new folder name:");
             
             // Validate folder name input
             if (folderName == null || folderName.trim().isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Folder name cannot be empty.");
                 return;
             }

             File newFolder = new File(destDir, folderName.trim());

             // If folder exists, confirm reuse
             if (newFolder.exists()) {
                 int overwrite = JOptionPane.showConfirmDialog(
                     this,
                     "Folder already exists. Use it?",
                     "Confirm Folder",
                     JOptionPane.YES_NO_OPTION
                 );
                 if (overwrite != JOptionPane.YES_OPTION) return;
             } else {
                 // Attempt to create new folder
                 if (!newFolder.mkdir()) {
                     JOptionPane.showMessageDialog(this, "Failed to create folder.");
                     return;
                 }
             }

             // Set the new folder as the destination directory
             destDir = newFolder;
         }

         // Create the full destination file path (same name as source)
         File destFile = new File(destDir, selected.getName());

         // If the destination file already exists, confirm before overwriting
         if (destFile.exists()) {
             int confirm = JOptionPane.showConfirmDialog(
                 this,
                 "File already exists. Overwrite?",
                 "Confirm Overwrite",
                 JOptionPane.YES_NO_OPTION
             );
             if (confirm != JOptionPane.YES_OPTION) return;
         }

         try {
             // Copying a directory requires recursive traversal
             if (selected.isDirectory()) {
                 Files.walkFileTree(
                     selected.toPath(),
                     new CopyDirVisitor(selected.toPath(), destFile.toPath())
                 );
             } else {
                 // For files, use standard file copy
                 Files.copy(
                     selected.toPath(),
                     destFile.toPath(),
                     StandardCopyOption.REPLACE_EXISTING
                 );
             }

             // If we're performing a move, delete the original after copying
             if (move) {
                 if (selected.isDirectory()) {
                     deleteDirectory(selected); // recursive delete
                 } else {
                     selected.delete();
                 }
             }

             // Reload current directory contents to reflect changes
             loadFiles(currentDirectory);

             // Show success message
             JOptionPane.showMessageDialog(this, (move ? "Moved" : "Copied") + " successfully!");

         } catch (IOException ex) {
             // If any file error occurs during copy/move
             JOptionPane.showMessageDialog(this, "Error during copy/move.");
         }
     }
 }


    // Recursively delete a directory and its contents
    private void deleteDirectory(File dir) {
        File[] entries = dir.listFiles();
        if (entries != null) {
            for (File file : entries) {
                if (file.isDirectory()) {
                    deleteDirectory(file); // recursive
                } else {
                    file.delete();
                }
            }
        }
        dir.delete(); // finally delete the folder itself
    }

    // Main method to start the program
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileExplorer().setVisible(true));
    }
}

// Helper class to recursively copy folders and their contents
class CopyDirVisitor extends SimpleFileVisitor<Path> {
    private final Path sourcePath;
    private final Path targetPath;

    public CopyDirVisitor(Path sourcePath, Path targetPath) {
        this.sourcePath = sourcePath;
        this.targetPath = targetPath;
    }

    // Called before visiting a directory: create corresponding dir in target
    @Override
    public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
        Path targetDir = targetPath.resolve(sourcePath.relativize(dir));
        if (!Files.exists(targetDir)) {
            Files.createDirectory(targetDir);
        }
        return FileVisitResult.CONTINUE;
    }

    // Copy each file to the target folder
    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
        Path targetFile = targetPath.resolve(sourcePath.relativize(file));
        Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
        return FileVisitResult.CONTINUE;
    }
}
