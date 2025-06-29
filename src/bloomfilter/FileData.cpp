    #include "FileData.h"
    using namespace std;
    #include <filesystem>
    #include <vector>
    #include <iostream>
    
    // constructor gets file paths of the bit array and the url list path,if they dont exsit, creates them
    FileData :: FileData (const string& bitArrayPath, const string& urlListPath)
    : m_bitArrayPath(filesystem::absolute(bitArrayPath).string()),
     m_urlListPath(std::filesystem::absolute(urlListPath).string()) {
    
    //create data folder if it doesnt exist
    std::filesystem::create_directories(std::filesystem::path(m_bitArrayPath).parent_path());

    // creates bit array file if it doesnt exist if it exists opens it without clearing the existing one
    ofstream(bitArrayPath, ios::app).close();
    // creates url list file if it doesnt exist
    ofstream(urlListPath, ios::app).close();

     // load all urls into a set (for faster searching and deleting)
     ifstream infile(m_urlListPath);
     string line;
     while (getline(infile, line)) {
        if (!line.empty()) {
            m_urlsSet.insert(line);
        }
    }
    infile.close();
    }

    // save the bit array to *the file*
    void FileData :: saveBitArray(const int* bitArray, int size) const{
        //opens the file in the given path and overwrites it (trunc)
        ofstream arrayfile(m_bitArrayPath,ios::trunc);
        for(int i = 0; i< size; i++){
            arrayfile << bitArray[i] << ' ';
        }

        arrayfile.close();
    }

    // load the bit array from the file into the *bloom filter*
    void FileData :: loadBitArray(int* bitArray, int size) const{
       ifstream arrayfile(m_bitArrayPath);
       for(int i = 0; i< size; i++){
        arrayfile >> bitArray[i];
       }
       arrayfile.close();
    } 
    
    // checks if array is equal to the saved one
    bool FileData :: isEqual(int* bitArray, int size) const{
       int* savedArray = new int[size];
       // saves 
       ifstream arrayfile(m_bitArrayPath);
       for(int i = 0; i< size; i++){
        arrayfile >> savedArray[i];
       }
       arrayfile.close();
       //checks if the saved bit array is equal to saved one
       for(int i = 0; i< size; i++){
        if (bitArray[i] != savedArray[i]){
            //deletes memory
            // if at least one bit is different return false
            delete[] savedArray;
            return false;
        }
       }
       //deletes memory
       delete[] savedArray;
       return true;
    }

    // add url to the file (the black list)
    void FileData::addUrl(const string& url) {
    if (m_urlsSet.insert(url).second) { // not in set yet
        // Open in read-write mode, move to end
        fstream urlfile(m_urlListPath, ios::in | ios::out | ios::ate);
        if (urlfile.tellp() > 0) {
            urlfile.seekp(-1, ios::end);
            char lastChar;
            urlfile.get(lastChar);
            if (lastChar != '\n') {
                urlfile.clear(); // clear eof
                urlfile.seekp(0, ios::end);
                urlfile << '\n';
            }
        }
        else {
            urlfile.clear();
            urlfile.seekp(0, ios::end);
        }

        urlfile << url << '\n';
        urlfile.close();
    }
   }


    void FileData::deleteUrl(const string& url) {
        //if url was actually there and needed to be removed
        if (m_urlsSet.erase(url) == 1) {
            std::ofstream updatedFile(m_urlListPath, ios::trunc);
            //if file could not be open
            if (!updatedFile.is_open()) {
                cerr << "Failed to open file for writing.\n";
                return;
            }
    
            size_t count = 0;
            size_t total = m_urlsSet.size();
            //go over the file and updated it
            for (const auto& u : m_urlsSet) {
                updatedFile << u;
                count++;
                if (count < total) {
                    updatedFile << '\n';
                }
            }
    
            updatedFile.close();
        }
    }
    
    // Check if a url exists in the blacklist (need to search only at the set)
    bool FileData :: urlExists(const string& url) const{
        return m_urlsSet.find(url) != m_urlsSet.end();
    }