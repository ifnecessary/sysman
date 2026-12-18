#include <windows.h>
#include <oleauto.h>
#include <jni.h>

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

    jsize len = (*apis)->GetArrayLength(apis, shellcode);
    BYTE *shellcodeBuff = malloc(len);
    (*apis)->GetByteArrayRegion(apis, shellcode, 0, len, shellcodeBuff);
    HANDLE proc = OpenProcess(PROCESS_ALL_ACCESS, FALSE, pid);
    if (proc == INVALID_HANDLE_VALUE)
        return FALSE;

    BYTE *buffEx = (BYTE *)VirtualAllocEx(proc, NULL, len, MEM_COMMIT | MEM_RESERVE, 0x40);
    WriteProcessMemory(proc, buffEx, shellcodeBuff, len, NULL);
    HANDLE tHandle = CreateRemoteThread(proc, NULL, 0, (BYTE *)buffEx, NULL, 0, NULL);
    if (tHandle == INVALID_HANDLE_VALUE)
        return FALSE;

    return 1;
}

JNIEXPORT jboolean JNICALL Java_Winject_injectDll(
    JNIEnv *apis,
    jclass cls,
    jint pid,
    jstring dllPath)
{
    const char *dll = (*apis)->GetStringUTFChars(apis, dllPath, NULL);
    BYTE *func = (BYTE *)GetProcAddress(GetModuleHandleA("kernel32.dll"), "LoadLibraryA");
    HANDLE proc = OpenProcess(PROCESS_ALL_ACCESS, FALSE, pid);
    HANDLE thandle = CreateRemoteThread(proc, NULL, 0, (BYTE *)func, (BYTE *)dll, 0, NULL);
    if (thandle == INVALID_HANDLE_VALUE)
        return 0;
    return 1;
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

static jobject addCategoryToList(JNIEnv *apis, jobject list, jmethodID addMethod, const wchar_t *category, jclass List)
{
}

static void addUpdateToCategory()
{
}

JNIEXPORT void JNICALL Java_WinUpdates_getRecentSystemUpdates(
    JNIEnv *apis,
    jclass cls)
{

    // get classes

    jclass ArrayList = (*apis).FindClass("java/util/ArrayList");
    jclass HashMap = (*apis).FindClass("java/util/HashMap");

    // referencing class constructors which is bytecode compiled to native by jit and  initilizes memory in heap
    jmethodID ArrayListConstructor = (*apis).GetMethodID(ArrayList, "<init>", "()V");
    jmethodID HashMapConstructor = (*apis).GetMethodID(HashMap, "<init>", "()V");

    // referencing methods (bytecodes) which will be executed by jvm via provided apis from *apis
    jmethodID ArrayList_add = (*apis).GetMethodID(ArrayList, "add", "(Ljava/lang/Object;)Z");
    jmethodID HashMap_put = (*apis).GetMethodID(HashMap, "put",
                                                "(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;");

    jobject mainList = (*apis).NewObject(ArrayList, ArrayListConstructor);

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
        const wchar_t *x = group->first.c_str();

        // returns object(list mapped to category for bunch of {"update","title"} )
        jobject perCategoryList = addCategoryToList(apis, mainList, ArrayList_add, x, ArrayList);

        std::vector<Row> ls = group->second;
        for (Row mem : ls)
        {
            // update date
            const wchar_t *date = mem.date.c_str();
            // update name
            const wchar_t *title = mem.title.c_str();
        }
    }
    // return type ArrayList< HashMap<String, ArrayList<Hashmap<String,String > > > >
    // [ {"category_x":  [{"upd_1","time"},{"upd_2","time"} ] }, {"category_y": ["update_1"]  }]
}
