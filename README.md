# POC Pré-orçamento

Essa prova de conceito visa validar se é possível que uma aplicação gere um arquivo `.gcode` e a partir das informações contidas, gere um pré-orçamento, a princípio estimando o valor de venda do modelo.

Para realizar o cálculo, basta executar a seguinte chamada:

```shell
curl --location 'http://localhost:8080/orcamentos' \
  --form 'stl-file= ' #path para o arquivo .stl
```

## Requisitos

- Linux (distribuições baseadas em Debian/Ubuntu ou Fedora/RHEL)
  - Recomendado: Ubuntu 22.04 LTS ou superior / Fedora 40 ou superior
- Java 24
- [OrcaSlicer 2.3.2](https://github.com/OrcaSlicer/OrcaSlicer/releases/download/v2.3.2/OrcaSlicer_Linux_AppImage_Ubuntu2404_V2.3.2.AppImage)
- Template de configuração (.3mf). O template deve ser incluído na pasta `src/main/resources/slicer-config` 
  - Deve ser gerado dentro da interface do OrcaSlicer. A versão neste projeto é de uma `BambuLab A1`

### Dependências

- Fedora / RHEL
```shell
# Bibliotecas gráficas e dependências do AppImage
sudo dnf install -y \
    webkit2gtk4.1.x86_64 \
    mesa-compat-libOSMesa.x86_64 \
    mesa-libGL \
    mesa-libGLU \
    glew \
    glew-devel \
    libglvnd-glx \
    libglvnd-opengl \
    xorg-x11-server-Xvfb \
    fuse \
    fuse-libs \
    unzip \
    wget \
    curl
```
- Ubuntu / Debian
```shell
# Dependências para distribuições baseadas em Debian
sudo apt update
sudo apt install -y \
    libwebkit2gtk-4.0-37 \
    libosmesa6 \
    libgl1-mesa-glx \
    libglu1-mesa \
    libglew-dev \
    libglvnd0 \
    xvfb \
    fuse \
    unzip \
    wget \
    curl
```