import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.Date;

/**
 * Controller class for the photo album application.
 * Handles user interactions and updates the model accordingly.
 * Part of the MVC pattern implementation.
 */
public class PhotoAlbumController {
    private PhotoAlbumModel model;
    private PhotoAlbumView view;
    private JPanel controlPanel;

    /**
     * Constructs the PhotoAlbumController with the given model and view.
     * 
     * @param model the photo album model
     * @param view the photo album view
     */
    public PhotoAlbumController(PhotoAlbumModel model, PhotoAlbumView view) {
        this.model = model;
        this.view = view;
        initializeControls();
    }

    /**
     * Initializes the control panel with buttons.
     */
    private void initializeControls() {
        controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());

        JButton addButton = new JButton("Add Photo");
        JButton deleteButton = new JButton("Delete Photo");
        JButton nextButton = new JButton("Next");
        JButton previousButton = new JButton("Previous");
        JButton sortByNameButton = new JButton("Sort By Name");
        JButton sortByDateButton = new JButton("Sort By Date");
        JButton sortBySizeButton = new JButton("Sort By Size");

        // Add Photo button action listener
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addPhoto();
            }
        });

        // Delete Photo button action listener
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deletePhoto();
            }
        });

        // Next button action listener
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                nextPhoto();
            }
        });

        // Previous button action listener
        previousButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                previousPhoto();
            }
        });

        // Sort By Name button action listener
        sortByNameButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sortPhotos(new SortByName());
            }
        });

        // Sort By Date button action listener
        sortByDateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sortPhotos(new SortByDate());
            }
        });

        // Sort By Size button action listener
        sortBySizeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sortPhotos(new SortBySize());
            }
        });

        controlPanel.add(addButton);
        controlPanel.add(deleteButton);
        controlPanel.add(nextButton);
        controlPanel.add(previousButton);
        controlPanel.add(sortByNameButton);
        controlPanel.add(sortByDateButton);
        controlPanel.add(sortBySizeButton);

        view.add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Handles the add photo action.
     * Prompts user for photo details and adds it to the model.
     */
    private void addPhoto() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            @Override
            public boolean accept(File f) {
                if (f.isDirectory()) {
                    return true;
                }
                String name = f.getName().toLowerCase();
                return name.endsWith(".jpg") || name.endsWith(".jpeg") || 
                       name.endsWith(".png") || name.endsWith(".gif");
            }

            @Override
            public String getDescription() {
                return "Image Files (*.jpg, *.jpeg, *.png, *.gif)";
            }
        });

        int result = fileChooser.showOpenDialog(view);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            
            if (!selectedFile.exists()) {
                JOptionPane.showMessageDialog(view, 
                    "File does not exist!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            String name = JOptionPane.showInputDialog(view, 
                "Enter photo name:", 
                selectedFile.getName());
            
            if (name != null && !name.trim().isEmpty()) {
                Photo photo = new Photo(
                    name, 
                    selectedFile.getAbsolutePath(), 
                    new Date(), 
                    selectedFile.length()
                );
                model.addPhoto(photo);
            }
        }
    }

    /**
     * Handles the delete photo action.
     * Prompts user for photo name and removes it from the model.
     */
    private void deletePhoto() {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(view, 
                "No photos to delete!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = JOptionPane.showInputDialog(view, 
            "Enter photo name to delete:");
        
        if (name != null && !name.trim().isEmpty()) {
            boolean deleted = model.deletePhoto(name);
            if (!deleted) {
                JOptionPane.showMessageDialog(view, 
                    "Photo not found!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Handles the next photo navigation action.
     */
    private void nextPhoto() {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(view, 
                "No photos in album!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!model.hasNext()) {
            JOptionPane.showMessageDialog(view, 
                "Already at the last photo!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        model.nextPhoto();
    }

    /**
     * Handles the previous photo navigation action.
     */
    private void previousPhoto() {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(view, 
                "No photos in album!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!model.hasPrevious()) {
            JOptionPane.showMessageDialog(view, 
                "Already at the first photo!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        model.previousPhoto();
    }

    /**
     * Applies a sorting strategy to the photo collection.
     * This method demonstrates the Strategy pattern by accepting
     * a strategy object and applying it to the model.
     * 
     * @param strategy the sorting strategy to apply
     */
    private void sortPhotos(SortingStrategy strategy) {
        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(view, 
                "No photos to sort!", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        model.setSortingStrategy(strategy);
    }
}