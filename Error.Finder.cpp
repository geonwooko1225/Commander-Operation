#include <iostream>
#include <fstream>
#include <sstream>
#include <string>
#include <vector>
#include <cstdlib>

using namespace std;

// 문자열 전체 치환 유틸리티
void replaceAll(string& str, const string& from, const string& to) {
    if (from.empty()) return;
    size_t start_pos = 0;
    while ((start_pos = str.find(from, start_pos)) != string::npos) {
        str.replace(start_pos, from.length(), to);
        start_pos += to.length();
    }
}

// 파일 읽기
bool readFile(const string& path, string& outContent) {
    ifstream file(path, ios::binary);
    if (!file.is_open()) return false;
    stringstream buffer;
    buffer << file.rdbuf();
    outContent = buffer.str();
    file.close();
    return true;
}

// 파일 쓰기
bool writeFile(const string& path, const string& content) {
    ofstream file(path, ios::binary);
    if (!file.is_open()) return false;
    file << content;
    file.close();
    return true;
}

// 1. Homepage.java 자동 오류 탐지 및 복구
void auditAndFixJava(const string& filename) {
    cout << "[SCAN] " << filename << " 검사 중..." << endl;
    string code;
    if (!readFile(filename, code)) {
        cout << "  [ERROR] " << filename << " 파일을 찾을 수 없습니다." << endl;
        return;
    }

    int fixCount = 0;

    // 1) 마크다운 변환으로 손실된 Java 배열 대괄호([]) 자동 복구
    if (code.find("main(String args)") != string::npos) {
        replaceAll(code, "main(String args)", "main(String[] args)");
        cout << "  [AUTO-FIX] main(String args) -> main(String[] args) 복구 완료" << endl;
        fixCount++;
    }
    if (code.find("byte b =") != string::npos) {
        replaceAll(code, "byte b =", "byte[] b =");
        cout << "  [AUTO-FIX] byte b = -> byte[] b = 복구 완료" << endl;
        fixCount++;
    }
    if (code.find("String[]") == string::npos && code.find("new String{") != string::npos) {
        replaceAll(code, "new String{", "new String[]{");
        cout << "  [AUTO-FIX] new String{ -> new String[]{ 복구 완료" << endl;
        fixCount++;
    }

    // 2) 중괄호({ }) 짝 검사 및 자동 닫기
    int openBraces = 0, closeBraces = 0;
    bool inQuotes = false;
    for (size_t i = 0; i < code.size(); ++i) {
        if (code[i] == '"' && (i == 0 || code[i - 1] != '\\')) {
            inQuotes = !inQuotes;
        }
        if (!inQuotes) {
            if (code[i] == '{') openBraces++;
            else if (code[i] == '}') closeBraces++;
        }
    }

    if (openBraces > closeBraces) {
        int missing = openBraces - closeBraces;
        for (int i = 0; i < missing; ++i) {
            code += "\n}";
        }
        cout << "  [AUTO-FIX] 누락된 닫는 중괄호 '}' " << missing << "개 자동 추가 완료" << endl;
        fixCount++;
    } else if (closeBraces > openBraces) {
        cout << "  [WARN] 닫는 중괄호 '}'가 " << (closeBraces - openBraces) << "개 더 많습니다. 끝부분을 확인하세요." << endl;
    }

    if (fixCount > 0) {
        writeFile(filename, code);
        cout << "  [SAVED] " << filename << " 자동 패치 저장 완료 (" << fixCount << "건 수정)" << endl;
    } else {
        cout << "  [OK] 문법적 손상 없음" << endl;
    }
}

// 2. index.html 검정 화면 유발 태그 손상 탐지 및 복구
void auditAndFixHtml(const string& filename) {
    cout << "[SCAN] " << filename << " 검사 중..." << endl;
    string html;
    if (!readFile(filename, html)) {
        cout << "  [ERROR] " << filename << " 파일을 찾을 수 없습니다." << endl;
        return;
    }

    int fixCount = 0;

    // <style> 태그가 열렸는데 </style>가 없는 경우 (검정 화면 주원인)
    if (html.find("<style>") != string::npos && html.find("</style>") == string::npos) {
        size_t headEnd = html.find("</head>");
        if (headEnd != string::npos) {
            html.insert(headEnd, "\n</style>\n");
            cout << "  [AUTO-FIX] 닫히지 않은 </style> 태그 자동 삽입 완료" << endl;
            fixCount++;
        }
    }

    // <script> 태그가 열렸는데 </script>가 없는 경우
    if (html.find("<script>") != string::npos && html.find("</script>") == string::npos) {
        size_t bodyEnd = html.find("</body>");
        if (bodyEnd != string::npos) {
            html.insert(bodyEnd, "\n</script>\n");
            cout << "  [AUTO-FIX] 닫히지 않은 </script> 태그 자동 삽입 완료" << endl;
            fixCount++;
        }
    }

    // </html> 누락 복구
    if (html.find("</html>") == string::npos) {
        html += "\n</body>\n</html>\n";
        cout << "  [AUTO-FIX] 누락된 </body></html> 태그 복구 완료" << endl;
        fixCount++;
    }

    if (fixCount > 0) {
        writeFile(filename, html);
        cout << "  [SAVED] " << filename << " 자동 패치 저장 완료 (" << fixCount << "건 수정)" << endl;
    } else {
        cout << "  [OK] HTML 구조 정상" << endl;
    }
}

int main() {
    cout << "==========================================================" << endl;
    cout << "  COMMANDER OPERATION // C++ AUTO ERROR FINDER & HEALER" << endl;
    cout << "==========================================================" << endl;

    auditAndFixJava("Homepage.java");
    auditAndFixHtml("index.html");

    cout << "\n[VERIFY] 자바 컴파일러(javac) 직접 검증 실행 중..." << endl;
    int result = system("javac -encoding UTF-8 Homepage.java");

    if (result == 0) {
        cout << "==========================================================" << endl;
        cout << "  [SUCCESS] 컴파일 100% 성공! Render 배포 준비 완료!" << endl;
        cout << "==========================================================" << endl;
    } else {
        cout << "==========================================================" << endl;
        cout << "  [FAILED] 추가 컴파일 오류가 감지되었습니다. 위 로그를 확인하세요." << endl;
        cout << "==========================================================" << endl;
    }

    return result;
}
