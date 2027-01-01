"""Run the public phase-two menus. Python 3.9+, no third-party dependencies.

Pass one or two compiled classpaths (classes directories or jars). With two,
compare the entire normalized transcript as well as each named expectation.
"""
import difflib
import re
import subprocess
import sys
import threading

ID = r"[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}"
MENU = "Select option: "


def normalize(text):
    # HashMap iteration order is undefined. Only sort unranked output blocks.
    text = re.sub(ID, "<id>", text)
    text = re.sub(r"REC-[A-F0-9]{6}", "<code>", text)
    text = re.sub(r"\d{4}-\d\d-\d\d(?:T[0-9:.]+)?", "<date>", text)
    for label in ["Category [", " [LOW STOCK]", "Product ["]:
        if label == "Product [" and "Choose sort option" in text:
            continue
        block = "(?m)(?:^" + re.escape(label) + r"[^\n]*\n)+"
        text = re.sub(block, lambda m: "".join(sorted(m[0].splitlines(True))), text)
    return text


def scenario(classpath):
    proc = subprocess.Popen(
        ["java", "-Dfile.encoding=UTF-8", "-Duser.language=en", "-Duser.country=US",
         "-cp", classpath, "org.example.Main"],
        stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        text=True, encoding="utf-8", bufsize=1)
    timer = threading.Timer(45, proc.kill)
    timer.start()
    transcript = []
    covered = set()

    def step(inputs=(), expected=(), stories=(), end=MENU):
        if inputs:
            proc.stdin.write("\n".join(map(str, inputs)) + "\n")
            proc.stdin.flush()
        out = ""
        while not out.endswith(end):
            ch = proc.stdout.read(1)
            if not ch:
                raise RuntimeError("Unexpected exit near " + out[-650:])
            out += ch
        for word in expected:
            if word not in re.sub(" +", " ", out):
                raise AssertionError(repr(word) + " missing in " + out[-950:])
        covered.update(stories)
        transcript.append(normalize(out))
        return out

    try:
        initial = step()
        book = re.search("Sample Book UUID: +(" + ID + ")", initial)[1]
        step([1, "Dana", "dana@example.com", "", "simple123"], ["Registration successful"], [1])
        step([1, "Dana", "dana@example.com", "", "simple123"], ["already registered"])
        step([2, "dana@example.com", "invalid"], ["Invalid login"])
        recovery = step([3, "dana@example.com"], end="Enter Recovery Token: ")
        code = re.search(r"REC-[A-F0-9]{6}", recovery)[0]
        step([code, "updated123"], ["reset successfully"], [4])
        step([2, "DANA@example.com", "updated123"], ["Login successful"], [2])
        step([4])
        step([1], ["Profile Info: ", "Dana"], [5])
        step([2, "Dana Example", "", ""], ["Profile updated"], [6])
        step([3], ["No addresses"])
        address = ["Dana Example", "09121110000", "Iran", "Tehran", "Azadi", "1234567890", "n"]
        step([4, "Home", *address], ["Address added"])
        step([5, 0, "Work", *address], ["Address updated"])
        step([3], ["Work"])
        step([6, 0], ["Address deleted"], [7])
        step([0])
        step([5], ["Logged out"], [3])
        step([4])
        step([1], ["ThinkPad", "Clean Code"], [8])
        step([2, "bad-id"], ["[Catalog Error]"])
        step([2, book], ["Stock: 3", "Clean Code"], [9])
        step([3, "Prentice"], ["Clean Code"], [10])
        step([3, "unavailable item"], ["No matching products"])
        ranked = step([4, "", "", "", "", "", "y", 1], ["Clean Code", "ThinkPad"], [11, 12])
        if ranked.index("Clean Code") > ranked.index("ThinkPad"):
            raise AssertionError("Incorrect price ordering")
        cats = step([5], ["Books", "Electronics"], [13], end="(or leave blank): ")
        books = re.search(r"Category \[(" + ID + r")\] Books", cats)[1]
        step([books], ["Clean Code"], [14])
        step([0])
        step([2, "ali@example.com", "pass123"], ["Login successful"])
        step([1])
        step([6, book, 4, "Sample"], ["Only customers who have purchased"])
        step([0])
        step([2])
        step([2, book, 4], ["[Cart Error]"])
        step([2, book, 1], ["added to cart"], [15])
        step([1], ["850000.00 IRR"], [16])
        step([3, book, 2], ["quantity updated"], [17])
        step([1], ["1700000.00 IRR"])
        step([4, book], ["removed from cart"], [18])
        step([2, book, 1])
        step([5], ["Cart cleared"], [19])
        step([2, book, 2])
        step([0])
        step([3])
        step([5], ["Simulate failure = true"])
        step([1, 99], ["Invalid shipping address selection"])
        receipt = step([1, 0, "y"], ["1700000.00 IRR", "PAYMENT_FAILED", "Payment FAILED"],
                       [20, 21, 22, 24])
        order = re.search(r"Order \[(" + ID + r")\]", receipt)[1]
        step([5], ["Simulate failure = false"])
        step([2, order], ["Payment SUCCESSFUL", "PAID"], [23, 25])
        step([2, order], ["Order is not payable"])
        step([3], [order, "PAID"], [26])
        step([4, order], ["Shipping Address", "Clean Code"], [27])
        step([0])
        step([2])
        step([1], ["cart is empty"])
        step([0])
        step([1])
        step([6, book, 5, "Excellent"], ["Review submitted"], [30, 31])
        step([2, book], ["Stock: 1", "Excellent", "5.0 / 5.0"], [32])
        step([0])
        step([5])
        step([2, "admin@shop.ir", "admin123"])
        step([1])
        step([1, ""], ["LOW STOCK", "Stock: 1"], [28])
        step([2, book, -4], ["[Admin Error]"])
        step([2, book, 6], ["Stock updated"], [29])
        step([1, books], ["Stock: 7"])
        step([3, "Special", "Demo"], ["Category created"])
        item = step([4, "Workbook", "Practice", "AUT", 250, 6, books], ["Product created"], [33])
        product = re.search(r"Product \[(" + ID + r")\]", item)[1]
        step([5, product, "Workbook 2", "Practice", "AUT", 300, 6, books],
             ["Product updated"], [34])
        step([6, product], ["Product deactivated"], [35])
        step([7, 2], ["PAID", order], [36])
        step([7, 3], ["No orders found"])
        step([0])
        step([4])
        step([0], end="Goodbye!\n")
        if proc.wait(timeout=8) or covered != set(range(1, 37)):
            raise AssertionError(f"Incomplete story coverage: {covered}")
        return transcript
    finally:
        timer.cancel()
        if proc.poll() is None:
            proc.kill()
        proc.wait()


if __name__ == "__main__":
    if len(sys.argv) not in (2, 3):
        sys.exit("Usage: python check_cli.py [old-classpath] new-classpath")
    runs = [scenario(path) for path in sys.argv[1:]]
    for path, run in zip(sys.argv[1:], runs):
        print(f"PASS: {path} | US01-US36 | {len(run)} interaction steps")
    if len(runs) == 2:
        before, after = runs
        if before != after:
            print("".join(difflib.unified_diff("".join(before).splitlines(True),
                                               "".join(after).splitlines(True))))
            sys.exit("Different transcripts")
        print("MATCH: normalized CLI transcripts")
