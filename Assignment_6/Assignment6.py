# Step 1: import Canvas class from tkinter package

# Step 2: store the size of the canvas to later display rectangles on
#           - this will be given, and be big enough to fit the rectangles
#           - stored in canvasSize tuple

# Step 3: Create Rectangle class
#           - takes h, w, x, and y
#               - x and y are origin point default zero. upper left corner

# Step 4: Store rectangles in list
#           - stored in allRect

# Step 5: Pass allRect and canvasSize to def pack(allRect,canvasSize)
#           - this is where we find an external library to organize rectangles

# Step 6: In main, call functions and display


# Problem to solve: find a way to take x and y and manipulate them so that rectangles dont overlap
# HINT: Bin packing problem. use external library

# INPUT: 
#   1   *name of class being executed*
#   2   *filepath*

# .txt example: 
#   1   *h,w of canvas*
#   2   *h,w of rectangle*
#   3   "
#   4   " and so on...

#===============================================================#

# class CustomCanvas:
# class Rectangle:
# def pack(allRect,canvasSize):
# def main():

import sys                                                  #for file reading and i/o
import tkinter as tk                                        #for CustomCanvas wrapper
from rectpack import (          #other ways to pack to try on 95% FILL
    newPacker,
    MaxRectsBssf,
    MaxRectsBaf,
    MaxRectsBlsf,
    SkylineMwf,
    SkylineMwfl,
    GuillotineBssfSas,
    SORT_AREA,
    SORT_LSIDE,
    SORT_SSIDE,
    SORT_DIFF,
)                               #to pack rectangles into CustomCanvas


# Creating the rectangle blueprint
class Rectangle:
    def __init__(self, height: int, width: int, x: int = 0, y: int = 0):
            # save the rectangle passed through
            self.height = height
            self.width = width
            self.x = x
            self.y = y

def pack(allRect: list, canvasSize: tuple) -> list:
     # Finds non-overlapping x,y positions for list of allRects inside canvasSize
     # Returns new list of coords of positioned rects
    
    canvas_height, canvas_width = canvasSize #stores the necessary values passed in by canvasSize tuple

    # # Set up packer:
    # packer = newPacker(pack_algo=MaxRectsBssf, sort_algo=SORT_AREA, rotation=False) #? go to documentation to explain arguments

    # Different combinations of packing strategies and sorting orders
    pack_algos = [
        MaxRectsBssf,
        MaxRectsBaf,
        MaxRectsBlsf,
        SkylineMwf,
        SkylineMwfl,
        GuillotineBssfSas,
    ]
    sort_algos = [SORT_AREA, SORT_LSIDE, SORT_SSIDE, SORT_DIFF]

    best_result = []

    #Try the liist of algos
    for p_algo in pack_algos:
        for s_algo in sort_algos:
            packer = newPacker(pack_algo=p_algo, sort_algo=s_algo, rotation=False)
            # Feed rects into packer
            for index, rect in enumerate(allRect):      #? what is enumerate
                packer.add_rect(rect.width, rect.height, rid=index)    #? rid=index
            
            # Tell packer canvas size
            packer.add_bin(canvas_width, canvas_height)

            # Run packer
            packer.pack()

            # Output packed rectangle coords
            current_result = []
            for packed_info in packer.rect_list():
                    _, x, y, w, h, _ = packed_info
                    current_result.append(Rectangle(height=h, width=w, x=x, y=y))

                    # If every single rectangle fit, return immediately!
            if len(current_result) == len(allRect):
                return current_result

            # Otherwise, keep track of the best partial fit justin case
            if len(current_result) > len(best_result):
                best_result = current_result

    return best_result


# Build a drawing window using wrapper CustomCanvas to simplify tkinter lib
class CustomCanvas:
    def __init__(self, height: int, width: int):
        # 1. Create main app window
        self.root = tk.Tk()                            #?
        self.root.title("Assignment 6")                #?
        
        # 2. Create blank canvas inside window
        self.height = height
        self.width = width
        self.canvas = tk.Canvas(self.root, height=self.height, width=self.width, bg="black") 
        self.canvas.pack()  # Places canvas into window

    def draw_rectangle(self, rect: Rectangle, color: str = "green"):
        # Draws one rectangle object onto the canvas

        # Calculate topleft (tl) and bottom right (br) corners of rectangle
        xtl = rect.x
        ytl = rect.y
        xbr = rect.x + rect.width
        ybr = rect.y + rect.height

        # draw it onto canvas
        self.canvas.create_rectangle(xtl, ytl, xbr, ybr, fill=color, outline="black")   #what is this calling?

    def display(self):
        self.root.mainloop()        #keeps window on screen until closed




def main():
    # 1. get filename from terminal
    filepath = sys.argv[1]

    # 2. Open file. Read all non-blank lines
    with open(filepath, "r") as file:
        lines = [line.strip() for line in file if line.strip()]

    # 3. Line 0 is canvas size: h,w
    first_line = lines[0].split(",")
    canvas_height = int(first_line[0].strip())
    canvas_width = int(first_line[1].strip())

    # 4. read rectangle lines
    rectangles = []
    for line in lines[1:]:
        parts = line.split(",")
        h = int(parts[0].strip())
        w = int(parts[1].strip())
        rectangles.append(Rectangle(h, w))

    # 5. pack rects
    packed_rects = pack(rectangles, (canvas_height, canvas_width))

    # 6. create window, draw rectangles, show up
    canvas = CustomCanvas(canvas_height, canvas_width)
    for rect in packed_rects:
        canvas.draw_rectangle(rect, color="green")

    canvas.display()

if __name__ == "__main__":
    main()


