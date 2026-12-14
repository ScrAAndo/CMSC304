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

import tkinter as tk

# Build a drawing window using wrapper CustomCanvas to simplify tkinter lib
class CustomCanvas:
    def __init__(self, height: int, width: int):
        # 1. Create main app window
        self.root = tk.TK()                            #?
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



# Creating the rectangle blueprint
class Rectangle:
    def __init__(self, height: int, width: int, x: int = 0, y: int = 0):
            # save the rectangle passed through
            self.height = height
            self.width = width
            self.x = x
            self.y = y

# Build a drawing window using wrapper CustomCanvas to simplify tkinter lib
#