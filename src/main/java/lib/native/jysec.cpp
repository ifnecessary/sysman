#include <windows.h>
#include <oleauto.h>
#include <jni.h>
#include <cwchar>
#include <iostream>
#include <string>
#include <vector>
#include <map>
#include <winevt.h>
#pragma comment(lib, "wevtapi.lib")

BOOL APIENTRY DllMain(HMODULE hModule, DWORD ul_reason_for_call, LPVOID lpReserved)
{
    switch (ul_reason_for_call)
    {
    case DLL_PROCESS_ATTACH:
    case DLL_THREAD_ATTACH:
    case DLL_THREAD_DETACH:
    case DLL_PROCESS_DETACH:
        break;
    }

    return TRUE;
}

// JNI function implementations. called by JVM

// automatically executed by JVM when dll attached to it
jint JNI_OnLoad(JavaVM *vm, void *reserved)
{

    // register function table 4 faster lookup
    return 0;
}

void JNI_OnUnload(JavaVM *vm, void *reserved)
{
}

// --------------------------------------------Winject--------------------------------------------
JNIEXPORT jboolean JNICALL Java_Winject_injectCode(
    JNIEnv *apis,
    jclass cls,
    jint pid,
    jbyteArray shellcode)
{

    jsize len = (*apis).GetArrayLength(shellcode);
    jbyte *shellcodeBuff = (*apis).GetByteArrayElements(shellcode, NULL);

    HANDLE proc = OpenProcess(PROCESS_ALL_ACCESS, FALSE, pid);
    if (proc == INVALID_HANDLE_VALUE)
        return JNI_FALSE;

    BYTE *buffEx = (BYTE *)VirtualAllocEx(proc, NULL, len, MEM_COMMIT | MEM_RESERVE, 0x40);
    WriteProcessMemory(proc, buffEx, shellcodeBuff, len, NULL);
    HANDLE tHandle = CreateRemoteThread(proc, NULL, 0, (LPTHREAD_START_ROUTINE)buffEx, NULL, 0, NULL);
    if (tHandle == INVALID_HANDLE_VALUE)
        return JNI_FALSE;

    return JNI_TRUE;
}

JNIEXPORT jboolean JNICALL Java_Winject_injectDll(
    JNIEnv *apis,
    jclass cls,
    jint pid,
    jstring dllPath)
{
    const char *dll = (*apis).GetStringUTFChars(dllPath, NULL);
    BYTE *func = (BYTE *)GetProcAddress(GetModuleHandleA("kernel32.dll"), "LoadLibraryA");
    HANDLE proc = OpenProcess(PROCESS_ALL_ACCESS, FALSE, pid);
    HANDLE thandle = CreateRemoteThread(proc, NULL, 0, (LPTHREAD_START_ROUTINE)func, (BYTE *)dll, 0, NULL);
    if (thandle == INVALID_HANDLE_VALUE)
        return JNI_FALSE;
    return JNI_TRUE;
}

// ------------------------------------------------Winject--------------------------------------------

// -----------------------------------------------WinUpdates-----------------------------------------

static const wchar_t *PROVIDER = L"Microsoft-Windows-WindowsUpdateClient";

static std::wstring FormatEventMessage(EVT_HANDLE pub, EVT_HANDLE ev)
{
    DWORD used = 0;
    EvtFormatMessage(pub, ev, 0, 0, NULL, EvtFormatMessageEvent, 0, NULL, &used);
    if (GetLastError() != ERROR_INSUFFICIENT_BUFFER || used == 0)
        return L"";
    std::vector<wchar_t> buf(used);
    if (!EvtFormatMessage(pub, ev, 0, 0, NULL, EvtFormatMessageEvent,
                          used, buf.data(), &used))
        return L"";
    return buf.data();
}

static std::wstring EventDate(EVT_HANDLE ev)
{
    DWORD used = 0, props = 0;
    EvtRender(NULL, ev, EvtRenderEventXml, 0, NULL, &used, &props);
    if (used == 0)
        return L"";
    std::vector<wchar_t> buf(used);
    if (!EvtRender(NULL, ev, EvtRenderEventXml, used * sizeof(wchar_t),
                   buf.data(), &used, &props))
        return L"";
    std::wstring xml(buf.data());
    size_t p = xml.find(L"SystemTime='");
    if (p == std::wstring::npos)
        return L"";
    return xml.substr(p + 12, 10);
}

static std::wstring ExtractTitle(const std::wstring &msg)
{
    size_t p = msg.find(L"update: ");
    if (p == std::wstring::npos)
        return msg;
    std::wstring t = msg.substr(p + 8);
    while (!t.empty() && (t.back() == L'\r' || t.back() == L'\n' || t.back() == L' '))
        t.pop_back();
    return t;
}

static std::wstring Categorize(const std::wstring &t)
{
    auto has = [&](const wchar_t *s)
    { return t.find(s) != std::wstring::npos; };
    if (has(L"Windows 11, version") || has(L"Windows 10, version") || has(L"Feature"))
        return L"Feature Updates";
    if (has(L"Driver") || has(L"driver"))
        return L"Driver Updates";
    if (has(L"Definition") || has(L"Defender"))
        return L"Definition Updates";
    if (has(L"Security") || has(L"Preview") || has(L"Cumulative") || has(L".NET") || has(L"Update (KB"))
        return L"Quality Updates";
    return L"Other Updates";
}

typedef struct
{
    std::wstring date, title;
} Row;

static std::map<std::wstring, std::vector<Row>> getUpdates()
{
    EVT_HANDLE query = EvtQuery(NULL, L"System",
                                L"*[System[Provider[@Name='Microsoft-Windows-WindowsUpdateClient'] and (EventID=19)]]",
                                EvtQueryChannelPath | EvtQueryReverseDirection);
    if (!query)
    {
        wprintf(L"EvtQuery failed: %lu\n", GetLastError());
    }

    EVT_HANDLE pub = EvtOpenPublisherMetadata(NULL, PROVIDER, NULL, 0, 0);
    if (!pub)
    {
        wprintf(L"EvtOpenPublisherMetadata failed: %lu\n", GetLastError());
        EvtClose(query);
    }

    std::map<std::wstring, std::vector<Row>> groups;

    EVT_HANDLE events[16];
    DWORD returned = 0;
    while (EvtNext(query, 16, events, INFINITE, 0, &returned))
    {
        for (DWORD i = 0; i < returned; i++)
        {
            std::wstring msg = FormatEventMessage(pub, events[i]);
            std::wstring title = ExtractTitle(msg);
            std::wstring date = EventDate(events[i]);
            if (!title.empty())
                groups[Categorize(title)].push_back({date, title});
            EvtClose(events[i]);
        }
    }

    EvtClose(pub);
    EvtClose(query);

    return groups;
}

// ------------------------------------------------------WinUpdates-----------------------------------------------

static char *w2c(const wchar_t *);

static jobject addCategoryToList(
    JNIEnv *apis,
    jobject &list,
    jclass &Hashmap,
    jmethodID &hashMapInit,
    jmethodID &hashMapPut,
    const wchar_t *category

)
{
    // those apis for object allocation internally call JVM routines which are also used by jvm interpreter hahah
    // {"cat","hashmap"}
    jobject javaStringRef = (*apis).NewStringUTF(w2c(category));
    jobject categoryHashMap = (*apis).NewObject(Hashmap, hashMapInit);

    (*apis).CallObjectMethod(list, hashMapPut, javaStringRef, categoryHashMap);

    return categoryHashMap;
}

static void addUpdateToCategoryList(JNIEnv_ *apis,
                                    jobject ls,
                                    jmethodID hashMap_put,
                                    const char *title,
                                    const char *date)
{
    jobject titleJavaStr = (*apis).NewStringUTF(title);
    jobject dateJavaStr = (*apis).NewStringUTF(date);
    (*apis).CallObjectMethod(ls, hashMap_put, titleJavaStr, dateJavaStr);
}

JNIEXPORT jobject JNICALL Java_WinLogs_getRecentSystemUpdates(
    JNIEnv *apis,
    jclass cls)
{

    // get classes

    jclass HashMap = (*apis).FindClass("java/util/HashMap");

    // referencing class constructors which is bytecode compiled to native by jit and  initilizes memory in heap
    jmethodID HashMapConstructor = (*apis).GetMethodID(HashMap, "<init>", "()V");

    // referencing methods (bytecodes) which will be executed by jvm via provided apis from *apis
    jmethodID HashMap_put = (*apis).GetMethodID(HashMap, "put",
                                                "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");

    jobject mainList = (*apis).NewObject(HashMap, HashMapConstructor);

    std::map<std::wstring, std::vector<Row>>
        groups = getUpdates();
    const wchar_t *order[] = {L"Feature Updates", L"Quality Updates",
                              L"Driver Updates", L"Definition Updates", L"Other Updates"};
    for (const wchar_t *name : order)
    {
        // working on category
        auto group = groups.find(name);

        if (group == groups.end())
            continue;

        // update category
        const wchar_t *category = group->first.c_str();

        // returns object(list mapped to category for bunch of {"update","title"} )
        jobject perCategoryList = addCategoryToList(apis,
                                                    mainList,
                                                    HashMap,
                                                    HashMapConstructor,
                                                    HashMap_put,
                                                    category);

        std::vector<Row> ls = group->second;
        for (Row mem : ls)
        {
            // update date
            const wchar_t *date = mem.date.c_str();
            // update name
            const wchar_t *title = mem.title.c_str();
            const char *_title = w2c(title);
            const char *_date = w2c(date);
            addUpdateToCategoryList(
                apis,
                perCategoryList,
                HashMap_put,
                _title,
                _date);
        }
    }
    return mainList;
    // return type ArrayList< HashMap<String, ArrayList<Hashmap<String,String > > > >
    // [ {"category_x":  [{"upd_1","time"},{"upd_2","time"} ] }, {"category_y": ["update_1"]  }]
}

static char *w2c(const wchar_t *wideString)
{

    const wchar_t *wideStr = L"Hello, World! 🌍";
    std::mbstate_t state = std::mbstate_t();

    // 1. Get the required buffer size (excluding null terminator)
    std::size_t len = std::wcsrtombs(nullptr, &wideStr, 0, &state);

    if (len != static_cast<std::size_t>(-1))
    {
        // 2. Allocate buffer (+1 for null terminator) and convert
        std::vector<char> charBuf(len + 1);
        std::wcsrtombs(charBuf.data(), &wideStr, charBuf.size(), &state);
        std::cout << charBuf.data() << '\n';
        return charBuf.data();
    }
}