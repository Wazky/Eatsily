export function toLibraryRequest(library) {
    return {
        name: library.name,
        description: library.description,
        icon: library.icon,
        color: library.color,
        public: library.public
    };
}