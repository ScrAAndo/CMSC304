; Antoio Brozna

; Step 1: Install SBCL


; Problem 1: Define list and return it

(defun myList ()
 '(4 (7 22) "art" ("math" (8) 99) 100))

; Problem 2: leapYear
;leapYear optional parameter
;if year > 2026 -> return nil
; else, cons(leapYear (+ year 1))

(defun leapYear (&optional (year 1800))
    (cond ((> year 2026) nil)                   ;iterate
        ((and (zerop (mod year 4))              ;if mod 4
            (or (not (zerop (mod year 100)))    ;if mod 100
                (zerop (mod year 400))))        ;if mod 400
        (cons year (leapYear (+ year 1))))      ;then add to leapYear
        (t (leapYear (+ year 1)))))             ;next

; Problem 3: union
;if car list1 in cdr list1, or list2 -> skip
;if car list2 in cdr list2 -> skip

(defun union- (list1 list2)
    (cond ((and (null list1) (null list2)) nil)                         ;if conditional: not empty list
            ((not (null list1))                                         ;in non-empty list1...
            (if (or (member (car list1) (cdr list1) :test #'equal)      ;is there a dupilcate?  
                    (member (car list1) list2 :test #'equal))           ;in other list?
                (union- (cdr list1) list2)                              ;recursiver call across list
                (cons (car list1) (union- (cdr list1) list2))))         ;join unique characters and call recursively
            (t
             (if (member (car list2) (cdr list2) :test #'equal)         ;other list same thing
                (union- nil (cdr list2))
                (cons (car list2) (union- nil (cdr list2)))))))

; Problem 4: avg
;tail recursive

(defun avg (aList &optional (sum 0) (count 0))
    (if (null aList)                                            ;when alist empty 
        (if (zerop count)                                       ;if count 0
            nil                                                 ;return nil
            (/ sum count))                                      ;otherwise divide sum by count
        (avg (cdr aList) (+ sum (car aList)) (+ count 1))))     ;tail recurion by storing in aList


; Problem 5: isType
;checks if all characters are of single type

(defun isType (dataType)
    (lambda (x)                 ;returns false if x isnt the same
        (typep x dataType)))    ;checks if x and datatype are the same

; Problem 6: taxCalculator
;tail recurion with list building
; cons builds lists back to front, but tail recurion $optional (acc nil) builds in reverse

(defun taxCalculator (limit rate values &optional (acc nil))
    (if (null values)                                                   ;tail recursion
        (reverse acc)                                                   ;reverse after tail recurioning
        (let* ((curr (car values))                                   
                ( updated (if (> curr limit) (* curr rate) curr)))      ;if curr > limit then curr * limit and update curr
        (taxCalculator limit rate (cdr values) (cons updated acc)))))

; Problem 7: clean
;keep elements where (funcall aFunc elem) = T
;recursively filter nested sublists

(defun clean (aFunc aList)
;Handle 4 cases
    ;Case 1: empty list -> return null
    (cond ((null aList) nil)
    ;Case 2: nested list
        ((listp (car aList))
        (cons (clean aFunc (car aList))         ;recursively clean 
            (clean aFunc (cdr aList))))
    ;Case 3: predicate passes
        ((funcall aFunc (car aList))
    ;Case 4: predicate skip fails
        (cons (car aList)                       ;skip
            (clean aFunc (cdr aList))))
        (t
        (clean aFunc(cdr aList)))))


; Problem 8: threeWayBranch
;Macro without cond
; ' : builds code template
; , : insters parameters into template

(defmacro threeWayBranch (x y z)
    `(if ,(car x)
        (progn ,@(cdr x))
        (if ,(car y)
            (progn ,@(cdr y))
            (if ,(car z)
                (progn ,@(cdr z))
                nil))))

                ;gittest